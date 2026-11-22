package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.event.ApprovalRequestedEvent;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationDto;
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
import app.ninjin.springboottemplate.application.domain.ApplicationNotSentBackException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.NoCurrentStepException;
import app.ninjin.springboottemplate.application.domain.ResolvedStep;
import app.ninjin.springboottemplate.application.domain.RouteTemplateNotConfiguredException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 申請の更新系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class ApplicationCommandService implements ApplicationCommandUseCase {

  private final ApplicationRepository applicationRepository;
  private final ApprovalRouteRepository approvalRouteRepository;
  private final ApplicationTypeReferenceRepository applicationTypeReferenceRepository;
  private final FormFieldReferenceRepository formFieldReferenceRepository;
  private final RouteTemplateReferenceRepository routeTemplateReferenceRepository;
  private final ApplicantReferenceRepository applicantReferenceRepository;
  private final RouteResolutionService routeResolutionService;
  private final ApplicationEventPublisher eventPublisher;

  @Override
  public ApplicationDto create(
      Long applicationTypeId, Long applicantId, String title, Map<Long, String> formValues) {
    ApplicationTypeReferenceRepository.ApplicationTypeReference applicationType =
        applicationTypeReferenceRepository
            .findById(applicationTypeId)
            .filter(t -> t.enabled())
            .orElseThrow(
                () -> new IllegalArgumentException("有効な申請種別が見つかりません: ID=" + applicationTypeId));

    Long applicationId = applicationRepository.insert(applicationType.id(), applicantId, title);
    saveFormValues(applicationId, applicationType.id(), formValues);

    return ApplicationDtoMappers.toDto(
        applicationRepository
            .findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException(applicationId)));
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

    resolvedSteps.stream()
        .filter(step -> step.initialStatus() == ApprovalStepStatus.CURRENT)
        .findFirst()
        .ifPresent(
            firstStep ->
                eventPublisher.publishEvent(
                    new ApprovalRequestedEvent(
                        applicationId,
                        app.title(),
                        applicant.name(),
                        Set.of(firstStep.assigneeId()))));
  }

  @Override
  public void resubmit(
      Long applicationId, Long applicantId, String title, Map<Long, String> formValues) {
    Application app =
        applicationRepository
            .findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException(applicationId));
    if (app.status() != ApplicationStatus.SENT_BACK) {
      throw new ApplicationNotSentBackException(applicationId);
    }
    app.assertOwnedBy(applicantId);

    applicationRepository.updateTitleAndStatus(applicationId, title, ApplicationStatus.DRAFT);
    saveFormValues(applicationId, app.applicationTypeId(), formValues);

    ApprovalRoute route = findRoute(applicationId);
    approvalRouteRepository.updateStepsStatusBetween(
        route.id(), 0, Integer.MAX_VALUE, ApprovalStepStatus.WAITING);

    List<ApprovalStep> steps = approvalRouteRepository.findStepsByRouteId(route.id());
    ApprovalStep firstStep =
        steps.stream()
            .min(Comparator.comparingInt(ApprovalStep::stepOrder))
            .orElseThrow(() -> new NoCurrentStepException(applicationId));

    approvalRouteRepository.updateStepStatus(firstStep.id(), ApprovalStepStatus.CURRENT);
    applicationRepository.updateStatus(applicationId, ApplicationStatus.IN_PROGRESS);

    String applicantName = applicantReferenceRepository.findUserNameById(applicantId).orElse("不明");
    eventPublisher.publishEvent(
        new ApprovalRequestedEvent(
            applicationId, title, applicantName, Set.of(firstStep.assigneeId())));
  }

  private Application findOwnedApplication(Long applicationId, Long applicantId) {
    Application app =
        applicationRepository
            .findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException(applicationId));
    app.assertOwnedBy(applicantId);
    return app;
  }

  private void assertDraft(Application app) {
    if (app.status() != ApplicationStatus.DRAFT) {
      throw new ApplicationNotInDraftException(app.id());
    }
  }

  private ApprovalRoute findRoute(Long applicationId) {
    return approvalRouteRepository
        .findRouteByApplicationId(applicationId)
        .orElseThrow(() -> new NoCurrentStepException(applicationId));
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
}
