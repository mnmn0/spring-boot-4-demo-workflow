package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.ApprovalCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalActionRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.application.port.out.ProxyApprovalRepository;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationNotApprovableException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotSentBackException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalActionType;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import app.ninjin.springboottemplate.application.domain.InvalidSendBackTargetException;
import app.ninjin.springboottemplate.application.domain.NoCurrentStepException;
import app.ninjin.springboottemplate.application.domain.NotCurrentStepAssigneeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 承認操作に関する更新系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class ApprovalCommandService implements ApprovalCommandUseCase {

  private static final int SEND_BACK_TO_APPLICANT = -1;
  private static final ZoneId DEFAULT_ZONE_ID = ZoneId.systemDefault();

  private final ApplicationRepository applicationRepository;
  private final ApprovalRouteRepository approvalRouteRepository;
  private final ApprovalActionRepository approvalActionRepository;
  private final FormFieldReferenceRepository formFieldReferenceRepository;
  private final ProxyApprovalRepository proxyApprovalRepository;

  @Override
  public void approve(
      Long applicationId,
      Long actorId,
      @Nullable Long proxyOriginalUserId,
      @Nullable String comment) {
    findInProgressApplication(applicationId);
    ApprovalRoute route = findRoute(applicationId);
    ApprovalStep currentStep = findCurrentStep(route.id(), applicationId);
    assertAssignee(currentStep, actorId, proxyOriginalUserId, applicationId);

    approvalRouteRepository.updateStepStatus(currentStep.id(), ApprovalStepStatus.APPROVED);

    Optional<ApprovalStep> nextStep =
        approvalRouteRepository.findNextWaitingStep(route.id(), currentStep.stepOrder());
    if (nextStep.isPresent()) {
      approvalRouteRepository.updateStepStatus(nextStep.get().id(), ApprovalStepStatus.CURRENT);
    } else {
      applicationRepository.updateStatus(applicationId, ApplicationStatus.APPROVED);
    }

    approvalActionRepository.insert(
        currentStep.id(), actorId, proxyOriginalUserId, ApprovalActionType.APPROVE, comment, null);
  }

  @Override
  public void reject(
      Long applicationId, Long actorId, @Nullable Long proxyOriginalUserId, String comment) {
    findInProgressApplication(applicationId);
    ApprovalRoute route = findRoute(applicationId);
    ApprovalStep currentStep = findCurrentStep(route.id(), applicationId);
    assertAssignee(currentStep, actorId, proxyOriginalUserId, applicationId);

    approvalRouteRepository.updateStepStatus(currentStep.id(), ApprovalStepStatus.REJECTED);
    applicationRepository.updateStatus(applicationId, ApplicationStatus.REJECTED);

    approvalActionRepository.insert(
        currentStep.id(), actorId, proxyOriginalUserId, ApprovalActionType.REJECT, comment, null);
  }

  @Override
  public void sendBack(
      Long applicationId,
      Long actorId,
      @Nullable Long proxyOriginalUserId,
      int sendBackToStepOrder,
      String comment) {
    findInProgressApplication(applicationId);
    ApprovalRoute route = findRoute(applicationId);
    ApprovalStep currentStep = findCurrentStep(route.id(), applicationId);
    assertAssignee(currentStep, actorId, proxyOriginalUserId, applicationId);

    if (sendBackToStepOrder == SEND_BACK_TO_APPLICANT) {
      approvalRouteRepository.updateStepsStatusBetween(
          route.id(), 0, Integer.MAX_VALUE, ApprovalStepStatus.WAITING);
      approvalRouteRepository.updateStepStatus(currentStep.id(), ApprovalStepStatus.SENT_BACK);
      applicationRepository.updateStatus(applicationId, ApplicationStatus.SENT_BACK);
    } else {
      approvalRouteRepository.updateStepStatus(currentStep.id(), ApprovalStepStatus.SENT_BACK);
      ApprovalStep targetStep =
          approvalRouteRepository
              .findStepByRouteIdAndOrder(route.id(), sendBackToStepOrder)
              .orElseThrow(() -> new InvalidSendBackTargetException(sendBackToStepOrder));

      approvalRouteRepository.updateStepsStatusBetween(
          route.id(), sendBackToStepOrder + 1, currentStep.stepOrder(), ApprovalStepStatus.WAITING);
      approvalRouteRepository.updateStepStatus(targetStep.id(), ApprovalStepStatus.CURRENT);
    }

    approvalActionRepository.insert(
        currentStep.id(),
        actorId,
        proxyOriginalUserId,
        ApprovalActionType.SEND_BACK,
        comment,
        sendBackToStepOrder);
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
    if (!app.applicantId().equals(applicantId)) {
      throw new IllegalArgumentException("この申請を操作する権限がありません");
    }

    applicationRepository.updateTitleAndStatus(applicationId, title, ApplicationStatus.DRAFT);
    saveFormValues(applicationId, app.applicationTypeId(), formValues);

    ApprovalRoute route = findRoute(applicationId);
    approvalRouteRepository.updateStepsStatusBetween(
        route.id(), 0, Integer.MAX_VALUE, ApprovalStepStatus.WAITING);

    List<ApprovalStep> steps = approvalRouteRepository.findStepsByRouteId(route.id());
    steps.stream()
        .min(Comparator.comparingInt(ApprovalStep::stepOrder))
        .ifPresent(
            first ->
                approvalRouteRepository.updateStepStatus(first.id(), ApprovalStepStatus.CURRENT));

    applicationRepository.updateStatus(applicationId, ApplicationStatus.IN_PROGRESS);
  }

  @Override
  public void circulate(Long applicationId, Long actorId, @Nullable Long proxyOriginalUserId) {
    findInProgressApplication(applicationId);
    ApprovalRoute route = findRoute(applicationId);
    ApprovalStep currentStep = findCurrentStep(route.id(), applicationId);

    if (currentStep.approvalType() != ApprovalStepType.CIRCULATION) {
      throw new ApplicationNotApprovableException(applicationId);
    }
    assertAssignee(currentStep, actorId, proxyOriginalUserId, applicationId);

    approvalRouteRepository.updateStepStatus(currentStep.id(), ApprovalStepStatus.APPROVED);

    Optional<ApprovalStep> nextStep =
        approvalRouteRepository.findNextWaitingStep(route.id(), currentStep.stepOrder());
    if (nextStep.isPresent()) {
      approvalRouteRepository.updateStepStatus(nextStep.get().id(), ApprovalStepStatus.CURRENT);
    } else {
      applicationRepository.updateStatus(applicationId, ApplicationStatus.APPROVED);
    }

    approvalActionRepository.insert(
        currentStep.id(), actorId, proxyOriginalUserId, ApprovalActionType.CIRCULATE, null, null);
  }

  private Application findInProgressApplication(Long applicationId) {
    Application app =
        applicationRepository
            .findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException(applicationId));
    if (app.status() != ApplicationStatus.IN_PROGRESS) {
      throw new ApplicationNotApprovableException(applicationId);
    }
    return app;
  }

  private ApprovalRoute findRoute(Long applicationId) {
    return approvalRouteRepository
        .findRouteByApplicationId(applicationId)
        .orElseThrow(() -> new NoCurrentStepException(applicationId));
  }

  private ApprovalStep findCurrentStep(Long routeId, Long applicationId) {
    return approvalRouteRepository
        .findCurrentStepByRouteId(routeId)
        .orElseThrow(() -> new NoCurrentStepException(applicationId));
  }

  private void assertAssignee(
      ApprovalStep step, Long actorId, @Nullable Long proxyOriginalUserId, Long applicationId) {
    if (step.assigneeId().equals(actorId)) {
      return;
    }
    if (proxyOriginalUserId != null && step.assigneeId().equals(proxyOriginalUserId)) {
      boolean validProxy =
          proxyApprovalRepository
              .findActiveByProxyUserId(actorId, LocalDate.now(DEFAULT_ZONE_ID))
              .stream()
              .anyMatch(p -> p.originalUserId().equals(proxyOriginalUserId));
      if (validProxy) {
        return;
      }
    }
    throw new NotCurrentStepAssigneeException(applicationId, actorId);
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
}
