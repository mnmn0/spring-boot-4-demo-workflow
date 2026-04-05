package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.event.ApplicationApprovedEvent;
import app.ninjin.springboottemplate.application.application.event.ApplicationCirculatedEvent;
import app.ninjin.springboottemplate.application.application.event.ApplicationRejectedEvent;
import app.ninjin.springboottemplate.application.application.event.ApplicationSentBackEvent;
import app.ninjin.springboottemplate.application.application.event.ApprovalRequestedEvent;
import app.ninjin.springboottemplate.application.application.event.ProxyApprovedEvent;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalActionRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.ProxyApprovalRepository;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationNotApprovableException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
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
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 承認操作の更新系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class ApprovalCommandService implements ApprovalCommandUseCase {

  private static final int SEND_BACK_TO_APPLICANT = -1;
  private static final ZoneId DEFAULT_ZONE_ID = ZoneId.systemDefault();

  private final ApplicationRepository applicationRepository;
  private final ApprovalRouteRepository approvalRouteRepository;
  private final ApprovalActionRepository approvalActionRepository;
  private final ApplicantReferenceRepository applicantReferenceRepository;
  private final ProxyApprovalRepository proxyApprovalRepository;
  private final ApplicationEventPublisher eventPublisher;

  @Override
  public void approve(
      Long applicationId,
      Long actorId,
      @Nullable Long proxyOriginalUserId,
      @Nullable String comment) {
    Application app = findInProgressApplication(applicationId);
    ApprovalRoute route = findRoute(applicationId);
    ApprovalStep currentStep = findCurrentStep(route.id(), applicationId);
    assertAssignee(currentStep, actorId, proxyOriginalUserId, applicationId);

    approvalRouteRepository.updateStepStatus(currentStep.id(), ApprovalStepStatus.APPROVED);

    Optional<ApprovalStep> nextStep =
        approvalRouteRepository.findNextWaitingStep(route.id(), currentStep.stepOrder());
    if (nextStep.isPresent()) {
      approvalRouteRepository.updateStepStatus(nextStep.get().id(), ApprovalStepStatus.CURRENT);
      String applicantName =
          applicantReferenceRepository.findUserNameById(app.applicantId()).orElse("不明");
      eventPublisher.publishEvent(
          new ApprovalRequestedEvent(
              applicationId, app.title(), applicantName, Set.of(nextStep.get().assigneeId())));
    } else {
      applicationRepository.updateStatus(applicationId, ApplicationStatus.APPROVED);
      eventPublisher.publishEvent(
          new ApplicationApprovedEvent(applicationId, app.title(), app.applicantId()));
    }

    approvalActionRepository.insert(
        currentStep.id(), actorId, proxyOriginalUserId, ApprovalActionType.APPROVE, comment, null);

    if (proxyOriginalUserId != null) {
      String proxyUserName = applicantReferenceRepository.findUserNameById(actorId).orElse("不明");
      eventPublisher.publishEvent(
          new ProxyApprovedEvent(applicationId, app.title(), proxyUserName, proxyOriginalUserId));
    }
  }

  @Override
  public void reject(
      Long applicationId, Long actorId, @Nullable Long proxyOriginalUserId, String comment) {
    Application app = findInProgressApplication(applicationId);
    ApprovalRoute route = findRoute(applicationId);
    ApprovalStep currentStep = findCurrentStep(route.id(), applicationId);
    assertAssignee(currentStep, actorId, proxyOriginalUserId, applicationId);

    approvalRouteRepository.updateStepStatus(currentStep.id(), ApprovalStepStatus.REJECTED);
    applicationRepository.updateStatus(applicationId, ApplicationStatus.REJECTED);

    approvalActionRepository.insert(
        currentStep.id(), actorId, proxyOriginalUserId, ApprovalActionType.REJECT, comment, null);

    eventPublisher.publishEvent(
        new ApplicationRejectedEvent(applicationId, app.title(), app.applicantId()));
  }

  @Override
  public void sendBack(
      Long applicationId,
      Long actorId,
      @Nullable Long proxyOriginalUserId,
      int sendBackToStepOrder,
      String comment) {
    Application app = findInProgressApplication(applicationId);
    ApprovalRoute route = findRoute(applicationId);
    ApprovalStep currentStep = findCurrentStep(route.id(), applicationId);
    assertAssignee(currentStep, actorId, proxyOriginalUserId, applicationId);

    Long recipientUserId;
    if (sendBackToStepOrder == SEND_BACK_TO_APPLICANT) {
      approvalRouteRepository.updateStepsStatusBetween(
          route.id(), 0, Integer.MAX_VALUE, ApprovalStepStatus.WAITING);
      approvalRouteRepository.updateStepStatus(currentStep.id(), ApprovalStepStatus.SENT_BACK);
      applicationRepository.updateStatus(applicationId, ApplicationStatus.SENT_BACK);
      recipientUserId = app.applicantId();
    } else {
      approvalRouteRepository.updateStepStatus(currentStep.id(), ApprovalStepStatus.SENT_BACK);
      ApprovalStep targetStep =
          approvalRouteRepository
              .findStepByRouteIdAndOrder(route.id(), sendBackToStepOrder)
              .orElseThrow(() -> new InvalidSendBackTargetException(sendBackToStepOrder));

      approvalRouteRepository.updateStepsStatusBetween(
          route.id(), sendBackToStepOrder + 1, currentStep.stepOrder(), ApprovalStepStatus.WAITING);
      approvalRouteRepository.updateStepStatus(targetStep.id(), ApprovalStepStatus.CURRENT);
      recipientUserId = targetStep.assigneeId();
    }

    approvalActionRepository.insert(
        currentStep.id(),
        actorId,
        proxyOriginalUserId,
        ApprovalActionType.SEND_BACK,
        comment,
        sendBackToStepOrder);

    if (sendBackToStepOrder == SEND_BACK_TO_APPLICANT) {
      String actorName = applicantReferenceRepository.findUserNameById(actorId).orElse("不明");
      eventPublisher.publishEvent(
          new ApplicationSentBackEvent(applicationId, app.title(), actorName, recipientUserId));
    } else {
      String applicantName =
          applicantReferenceRepository.findUserNameById(app.applicantId()).orElse("不明");
      eventPublisher.publishEvent(
          new ApprovalRequestedEvent(
              applicationId, app.title(), applicantName, Set.of(recipientUserId)));
    }
  }

  @Override
  public void circulate(Long applicationId, Long actorId, @Nullable Long proxyOriginalUserId) {
    Application app = findInProgressApplication(applicationId);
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
      String applicantName =
          applicantReferenceRepository.findUserNameById(app.applicantId()).orElse("不明");
      eventPublisher.publishEvent(
          new ApplicationCirculatedEvent(
              applicationId, app.title(), applicantName, Set.of(nextStep.get().assigneeId())));
    } else {
      applicationRepository.updateStatus(applicationId, ApplicationStatus.APPROVED);
      eventPublisher.publishEvent(
          new ApplicationApprovedEvent(applicationId, app.title(), app.applicantId()));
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
}
