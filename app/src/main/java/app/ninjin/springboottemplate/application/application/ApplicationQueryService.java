package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalActionDisplay;
import app.ninjin.springboottemplate.application.application.port.in.FormValueDisplay;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository.ApplicationTypeReference;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalActionRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationFormValue;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 申請の参照系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ApplicationQueryService implements ApplicationQueryUseCase {

  private static final int PAGE_SIZE = 20;

  private final ApplicationRepository applicationRepository;
  private final ApprovalRouteRepository approvalRouteRepository;
  private final ApprovalActionRepository approvalActionRepository;
  private final ApplicationTypeReferenceRepository applicationTypeReferenceRepository;
  private final FormFieldReferenceRepository formFieldReferenceRepository;
  private final ApplicantReferenceRepository applicantReferenceRepository;

  @Override
  public ApplicationDetail findDetailById(Long applicationId) {
    Application app =
        applicationRepository
            .findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException(applicationId));

    String applicationTypeName =
        applicationTypeReferenceRepository
            .findById(app.applicationTypeId())
            .map(ApplicationTypeReference::name)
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

    List<ApprovalActionDisplay> approvalActions =
        approvalActionRepository.findByApplicationId(applicationId).stream()
            .map(
                s ->
                    new ApprovalActionDisplay(
                        s.stepOrder(), s.actorName(), s.actionType(), s.comment(), s.actedAt()))
            .toList();

    return new ApplicationDetail(
        app,
        applicationTypeName,
        applicantName,
        formValues,
        approvalRoute,
        approvalSteps,
        stepAssigneeNames,
        approvalActions);
  }

  @Override
  public ApplicationPage listByApplicant(
      Long applicantId,
      Set<ApplicationStatus> statuses,
      @Nullable Long applicationTypeId,
      @Nullable LocalDate dateFrom,
      @Nullable LocalDate dateTo,
      int page) {
    int safePage = Math.max(1, page);
    int offset = (safePage - 1) * PAGE_SIZE;

    List<ApplicationRepository.ApplicationSummaryRow> rows =
        applicationRepository.findByApplicantIdFiltered(
            applicantId, statuses, applicationTypeId, dateFrom, dateTo, offset, PAGE_SIZE);
    long totalCount =
        applicationRepository.countByApplicantIdFiltered(
            applicantId, statuses, applicationTypeId, dateFrom, dateTo);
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
  public List<ApplicationTypeInfo> listApplicationTypes() {
    return applicationTypeReferenceRepository.findAllEnabled().stream()
        .map(t -> new ApplicationTypeInfo(t.id(), t.name()))
        .toList();
  }

  @Override
  public Map<ApplicationStatus, Long> countByApplicantGroupedByStatus(Long applicantId) {
    Map<String, Long> raw = applicationRepository.countByApplicantIdGroupedByStatus(applicantId);
    Map<ApplicationStatus, Long> result = new HashMap<>();
    for (ApplicationStatus status : ApplicationStatus.values()) {
      result.put(status, raw.getOrDefault(status.name(), 0L));
    }
    return result;
  }

  @Override
  public List<ApplicationSummary> listRecentByApplicant(Long applicantId, int limit) {
    return applicationRepository.findRecentByApplicantId(applicantId, limit).stream()
        .map(
            r ->
                new ApplicationSummary(
                    r.id(),
                    r.title(),
                    r.applicationTypeName(),
                    ApplicationStatus.valueOf(r.status()),
                    r.createdAt()))
        .toList();
  }

  @Override
  public NewFormData getNewFormData(@Nullable Long applicationTypeId) {
    List<ApplicationTypeReference> types = applicationTypeReferenceRepository.findAllEnabled();

    if (types.isEmpty()) {
      return new NewFormData(types, List.of(), null);
    }

    Long selectedTypeId = applicationTypeId != null ? applicationTypeId : types.getFirst().id();
    List<FormFieldReference> fields =
        formFieldReferenceRepository.findByApplicationTypeId(selectedTypeId);

    return new NewFormData(types, fields, selectedTypeId);
  }

  @Override
  public EditFormData getEditFormData(Long applicationId, Long applicantId) {
    Application app =
        applicationRepository
            .findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException(applicationId));

    if (!app.applicantId().equals(applicantId)) {
      throw new IllegalArgumentException("この申請を操作する権限がありません");
    }

    String applicationTypeName =
        applicationTypeReferenceRepository
            .findById(app.applicationTypeId())
            .map(ApplicationTypeReference::name)
            .orElse("不明");

    List<FormFieldReference> fields =
        formFieldReferenceRepository.findByApplicationTypeId(app.applicationTypeId());

    List<ApplicationFormValue> storedValues =
        applicationRepository.findFormValuesByApplicationId(applicationId);
    Map<Long, String> formValueMap = new HashMap<>();
    for (ApplicationFormValue fv : storedValues) {
      if (fv.value() != null) {
        formValueMap.put(fv.formFieldDefinitionId(), fv.value());
      }
    }

    return new EditFormData(app, applicationTypeName, fields, formValueMap);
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
