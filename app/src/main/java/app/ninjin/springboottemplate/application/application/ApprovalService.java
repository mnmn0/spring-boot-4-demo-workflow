package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.event.ApplicationApprovedEvent;
import app.ninjin.springboottemplate.application.application.event.ApplicationCirculatedEvent;
import app.ninjin.springboottemplate.application.application.event.ApplicationRejectedEvent;
import app.ninjin.springboottemplate.application.application.event.ApplicationSentBackEvent;
import app.ninjin.springboottemplate.application.application.event.ApprovalRequestedEvent;
import app.ninjin.springboottemplate.application.application.event.ProxyApprovedEvent;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalPageDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalSummaryDto;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalActionRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository.PendingApprovalRow;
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
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 承認操作に関するユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class ApprovalService implements ApprovalUseCase {

  private static final int SEND_BACK_TO_APPLICANT = -1;
  private static final int PAGE_SIZE = 20;
  private static final ZoneId DEFAULT_ZONE_ID = ZoneId.systemDefault();

  private final ApplicationRepository applicationRepository;
  private final ApprovalRouteRepository approvalRouteRepository;
  private final ApprovalActionRepository approvalActionRepository;
  private final ApplicantReferenceRepository applicantReferenceRepository;
  private final FormFieldReferenceRepository formFieldReferenceRepository;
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
            first -> {
              approvalRouteRepository.updateStepStatus(first.id(), ApprovalStepStatus.CURRENT);
              String applicantName =
                  applicantReferenceRepository.findUserNameById(applicantId).orElse("不明");
              eventPublisher.publishEvent(
                  new ApprovalRequestedEvent(
                      applicationId, title, applicantName, Set.of(first.assigneeId())));
            });

    applicationRepository.updateStatus(applicationId, ApplicationStatus.IN_PROGRESS);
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

  @Override
  @Transactional(readOnly = true)
  public PendingApprovalPageDto listPendingApprovals(
      Long userId, @Nullable Long applicationTypeId, @Nullable String applicantName, int page) {
    return listPending(userId, ApprovalStepType.APPROVE, applicationTypeId, applicantName, page);
  }

  @Override
  @Transactional(readOnly = true)
  public PendingApprovalPageDto listPendingCirculations(Long userId, int page) {
    return listPending(userId, ApprovalStepType.CIRCULATION, null, null, page);
  }

  private PendingApprovalPageDto listPending(
      Long userId,
      ApprovalStepType approvalType,
      @Nullable Long applicationTypeId,
      @Nullable String applicantName,
      int page) {
    int safePage = Math.max(1, page);
    int offset = (safePage - 1) * PAGE_SIZE;

    List<Long> assigneeIds = buildAssigneeIds(userId);

    List<PendingApprovalRow> rows =
        approvalRouteRepository.findPendingApprovalsFiltered(
            assigneeIds, approvalType, applicationTypeId, applicantName, offset, PAGE_SIZE);
    long totalCount =
        approvalRouteRepository.countPendingApprovalsFiltered(
            assigneeIds, approvalType, applicationTypeId, applicantName);
    int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);

    Set<Long> proxyOriginalUserIds =
        assigneeIds.stream().filter(id -> !id.equals(userId)).collect(Collectors.toSet());

    List<PendingApprovalSummaryDto> items =
        rows.stream()
            .map(
                row -> {
                  boolean isProxy = proxyOriginalUserIds.contains(row.assigneeId());
                  String originalAssigneeName =
                      isProxy
                          ? applicantReferenceRepository
                              .findUserNameById(row.assigneeId())
                              .orElse("不明")
                          : null;
                  return new PendingApprovalSummaryDto(
                      row.stepId(),
                      row.applicationId(),
                      row.title(),
                      row.applicationTypeName(),
                      row.applicantName(),
                      row.stepOrder(),
                      isProxy,
                      originalAssigneeName,
                      row.createdAt());
                })
            .toList();

    return new PendingApprovalPageDto(items, totalCount, safePage, Math.max(1, totalPages));
  }

  private List<Long> buildAssigneeIds(Long userId) {
    List<Long> assigneeIds = new ArrayList<>();
    assigneeIds.add(userId);

    List<ProxyApproval> activeProxies =
        proxyApprovalRepository.findActiveByProxyUserId(userId, LocalDate.now(DEFAULT_ZONE_ID));
    for (ProxyApproval proxy : activeProxies) {
      assigneeIds.add(proxy.originalUserId());
    }

    return assigneeIds;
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
