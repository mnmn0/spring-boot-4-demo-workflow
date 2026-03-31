package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationUseCase;
import app.ninjin.springboottemplate.application.application.port.in.FormValueDisplay;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.UserReference;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.application.port.out.RouteTemplateReferenceRepository;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationFormValue;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotInDraftException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ResolvedStep;
import app.ninjin.springboottemplate.application.domain.RouteTemplateNotConfiguredException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 申請に関するユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class ApplicationService implements ApplicationUseCase {

  private static final int PAGE_SIZE = 20;

  private final ApplicationRepository applicationRepository;
  private final ApprovalRouteRepository approvalRouteRepository;
  private final ApplicationTypeReferenceRepository applicationTypeReferenceRepository;
  private final FormFieldReferenceRepository formFieldReferenceRepository;
  private final RouteTemplateReferenceRepository routeTemplateReferenceRepository;
  private final ApplicantReferenceRepository applicantReferenceRepository;
  private final RouteResolutionService routeResolutionService;

  @Override
  public Application create(
      Long applicationTypeId, Long applicantId, String title, Map<Long, String> formValues) {
    applicationTypeReferenceRepository
        .findById(applicationTypeId)
        .filter(t -> t.enabled())
        .orElseThrow(
            () -> new IllegalArgumentException("有効な申請種別が見つかりません: ID=" + applicationTypeId));

    Long applicationId = applicationRepository.insert(applicationTypeId, applicantId, title);
    saveFormValues(applicationId, applicationTypeId, formValues);

    return applicationRepository
        .findById(applicationId)
        .orElseThrow(() -> new ApplicationNotFoundException(applicationId));
  }

  @Override
  public void saveDraft(
      Long applicationId, Long applicantId, String title, Map<Long, String> formValues) {
    Application app = findOwnedApplication(applicationId, applicantId);
    assertDraft(app);

    applicationRepository.updateTitleAndStatus(applicationId, title, ApplicationStatus.DRAFT);
    saveFormValues(applicationId, app.applicationTypeId(), formValues);
  }

  @Override
  public void submit(Long applicationId, Long applicantId) {
    Application app = findOwnedApplication(applicationId, applicantId);
    assertDraft(app);

    Long routeTemplateId =
        routeTemplateReferenceRepository
            .findRouteTemplateIdByApplicationTypeId(app.applicationTypeId())
            .orElseThrow(() -> new RouteTemplateNotConfiguredException(app.applicationTypeId()));

    List<RouteTemplateReferenceRepository.RouteTemplateStepReference> templateSteps =
        routeTemplateReferenceRepository.findStepsByRouteTemplateId(routeTemplateId);
    if (templateSteps.isEmpty()) {
      throw new RouteTemplateNotConfiguredException(app.applicationTypeId());
    }

    Map<String, String> formValuesByFieldName =
        buildFormValuesByFieldName(applicationId, app.applicationTypeId());

    UserReference applicant =
        applicantReferenceRepository
            .findUserById(applicantId)
            .orElseThrow(() -> new IllegalArgumentException("申請者が見つかりません: ID=" + applicantId));

    List<ResolvedStep> resolvedSteps =
        routeResolutionService.resolve(templateSteps, formValuesByFieldName, applicant);

    Long routeId = approvalRouteRepository.insertRoute(applicationId);
    for (ResolvedStep step : resolvedSteps) {
      if (step.initialStatus() == ApprovalStepStatus.SKIPPED) {
        continue;
      }
      approvalRouteRepository.insertStep(
          routeId, step.stepOrder(), step.assigneeId(), step.approvalType(), step.initialStatus());
    }

    applicationRepository.updateStatus(applicationId, ApplicationStatus.IN_PROGRESS);
  }

  @Override
  @Transactional(readOnly = true)
  public Application findById(Long id) {
    return applicationRepository
        .findById(id)
        .orElseThrow(() -> new ApplicationNotFoundException(id));
  }

  @Override
  @Transactional(readOnly = true)
  public ApplicationDetail findDetailById(Long applicationId) {
    Application app =
        applicationRepository
            .findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException(applicationId));

    String applicationTypeName =
        applicationTypeReferenceRepository
            .findById(app.applicationTypeId())
            .map(t -> t.name())
            .orElse("不明");

    String applicantName =
        applicantReferenceRepository.findUserNameById(app.applicantId()).orElse("不明");

    List<FormValueDisplay> formValues =
        buildFormValueDisplays(applicationId, app.applicationTypeId());

    @Nullable ApprovalRoute approvalRoute =
        approvalRouteRepository.findRouteByApplicationId(applicationId).orElse(null);

    List<ApprovalStep> approvalSteps =
        approvalRoute != null
            ? approvalRouteRepository.findStepsByRouteId(approvalRoute.id())
            : List.of();

    Map<Long, String> stepAssigneeNames = new HashMap<>();
    for (ApprovalStep step : approvalSteps) {
      applicantReferenceRepository
          .findUserNameById(step.assigneeId())
          .ifPresent(name -> stepAssigneeNames.put(step.id(), name));
    }

    return new ApplicationDetail(
        app,
        applicationTypeName,
        applicantName,
        formValues,
        approvalRoute,
        approvalSteps,
        stepAssigneeNames);
  }

  @Override
  @Transactional(readOnly = true)
  public ApplicationPage listByApplicant(
      Long applicantId, Set<ApplicationStatus> statuses, int page) {
    int safePage = Math.max(1, page);
    int offset = (safePage - 1) * PAGE_SIZE;

    List<ApplicationRepository.ApplicationSummaryRow> rows =
        applicationRepository.findByApplicantId(applicantId, statuses, offset, PAGE_SIZE);
    long totalCount = applicationRepository.countByApplicantId(applicantId, statuses);
    int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);

    List<ApplicationSummary> items =
        rows.stream()
            .map(
                r ->
                    new ApplicationSummary(
                        r.id(),
                        r.title(),
                        r.applicationTypeName(),
                        ApplicationStatus.valueOf(r.status()),
                        r.createdAt()))
            .toList();

    return new ApplicationPage(items, totalCount, safePage, Math.max(1, totalPages));
  }

  @Override
  @Transactional(readOnly = true)
  public NewFormData loadNewFormData(@Nullable Long applicationTypeId) {
    List<ApplicationTypeReferenceRepository.ApplicationTypeReference> types =
        applicationTypeReferenceRepository.findAllEnabled();

    if (types.isEmpty()) {
      return new NewFormData(types, List.of(), null);
    }

    Long selectedId = applicationTypeId != null ? applicationTypeId : types.getFirst().id();
    List<FormFieldReferenceRepository.FormFieldReference> fields =
        formFieldReferenceRepository.findByApplicationTypeId(selectedId);

    return new NewFormData(types, fields, selectedId);
  }

  @Override
  @Transactional(readOnly = true)
  public EditFormData loadEditFormData(Long applicationId, Long applicantId) {
    Application app =
        applicationRepository
            .findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException(applicationId));

    String applicationTypeName =
        applicationTypeReferenceRepository
            .findById(app.applicationTypeId())
            .map(t -> t.name())
            .orElse("不明");

    List<FormFieldReferenceRepository.FormFieldReference> fields =
        formFieldReferenceRepository.findByApplicationTypeId(app.applicationTypeId());

    List<ApplicationFormValue> formValueList =
        applicationRepository.findFormValuesByApplicationId(applicationId);
    Map<Long, String> formValueMap = new HashMap<>();
    for (ApplicationFormValue fv : formValueList) {
      if (fv.value() != null) {
        formValueMap.put(fv.formFieldDefinitionId(), fv.value());
      }
    }

    return new EditFormData(app, applicationTypeName, fields, formValueMap);
  }

  @Override
  @Transactional(readOnly = true)
  public ApplicationDetailView findDetailForUser(Long applicationId, Long currentUserId) {
    ApplicationDetail detail = findDetailById(applicationId);

    boolean canApprove = false;
    boolean canResubmit = false;
    @Nullable String currentStepType = null;
    int currentStepOrder = -1;

    if (detail.application().status() == ApplicationStatus.IN_PROGRESS) {
      for (ApprovalStep step : detail.approvalSteps()) {
        if (step.status() == ApprovalStepStatus.CURRENT
            && step.assigneeId().equals(currentUserId)) {
          canApprove = true;
          currentStepType = step.approvalType().name();
          currentStepOrder = step.stepOrder();
          break;
        }
      }
    }

    if (detail.application().status() == ApplicationStatus.SENT_BACK
        && detail.application().applicantId().equals(currentUserId)) {
      canResubmit = true;
    }

    return new ApplicationDetailView(
        detail, canApprove, canResubmit, currentStepType, currentStepOrder);
  }

  private Application findOwnedApplication(Long applicationId, Long applicantId) {
    Application app =
        applicationRepository
            .findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException(applicationId));
    if (!app.applicantId().equals(applicantId)) {
      throw new IllegalArgumentException("この申請を操作する権限がありません");
    }
    return app;
  }

  private void assertDraft(Application app) {
    if (app.status() != ApplicationStatus.DRAFT) {
      throw new ApplicationNotInDraftException(app.id());
    }
  }

  private void saveFormValues(
      Long applicationId, Long applicationTypeId, Map<Long, String> formValues) {
    List<FormFieldReference> fields =
        formFieldReferenceRepository.findByApplicationTypeId(applicationTypeId);
    Set<Long> validFieldIds =
        fields.stream().map(FormFieldReference::id).collect(Collectors.toSet());

    for (Map.Entry<Long, String> entry : formValues.entrySet()) {
      if (validFieldIds.contains(entry.getKey())) {
        applicationRepository.upsertFormValue(applicationId, entry.getKey(), entry.getValue());
      }
    }
  }

  private Map<String, String> buildFormValuesByFieldName(
      Long applicationId, Long applicationTypeId) {
    List<ApplicationFormValue> formValues =
        applicationRepository.findFormValuesByApplicationId(applicationId);
    List<FormFieldReference> fields =
        formFieldReferenceRepository.findByApplicationTypeId(applicationTypeId);

    Map<Long, String> fieldIdToName =
        fields.stream()
            .collect(Collectors.toMap(FormFieldReference::id, FormFieldReference::fieldName));

    Map<String, String> result = new HashMap<>();
    for (ApplicationFormValue fv : formValues) {
      String fieldName = fieldIdToName.get(fv.formFieldDefinitionId());
      if (fieldName != null && fv.value() != null) {
        result.put(fieldName, fv.value());
      }
    }
    return result;
  }

  private List<FormValueDisplay> buildFormValueDisplays(
      Long applicationId, Long applicationTypeId) {
    List<ApplicationFormValue> formValues =
        applicationRepository.findFormValuesByApplicationId(applicationId);
    List<FormFieldReference> fields =
        formFieldReferenceRepository.findByApplicationTypeId(applicationTypeId);

    Map<Long, ApplicationFormValue> valueMap =
        formValues.stream()
            .collect(Collectors.toMap(ApplicationFormValue::formFieldDefinitionId, v -> v));

    return fields.stream()
        .map(
            field -> {
              ApplicationFormValue fv = valueMap.get(field.id());
              String value = fv != null ? fv.value() : null;
              return new FormValueDisplay(field.id(), field.fieldName(), field.label(), value);
            })
        .toList();
  }
}
