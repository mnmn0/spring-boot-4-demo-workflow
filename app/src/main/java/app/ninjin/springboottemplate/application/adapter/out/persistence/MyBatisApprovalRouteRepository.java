package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;

/** {@link ApprovalRouteRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisApprovalRouteRepository implements ApprovalRouteRepository {

  private final ApprovalRouteMapper mapper;

  @Override
  public Long insertRoute(Long applicationId) {
    return mapper.insertRoute(applicationId);
  }

  @Override
  public Long insertStep(
      Long approvalRouteId,
      int stepOrder,
      Long assigneeId,
      ApprovalStepType approvalType,
      ApprovalStepStatus status) {
    return mapper.insertStep(
        approvalRouteId, stepOrder, assigneeId, approvalType.name(), status.name());
  }

  @Override
  public Optional<ApprovalRoute> findRouteByApplicationId(Long applicationId) {
    return Optional.ofNullable(mapper.findRouteByApplicationId(applicationId))
        .map(row -> new ApprovalRoute(row.id(), row.applicationId(), row.createdAt()));
  }

  @Override
  public List<ApprovalStep> findStepsByRouteId(Long approvalRouteId) {
    return mapper.findStepsByRouteId(approvalRouteId).stream().map(this::toStep).toList();
  }

  @Override
  public int updateStepStatus(Long stepId, ApprovalStepStatus status) {
    return mapper.updateStepStatus(stepId, status.name());
  }

  @Override
  public int updateStepsStatusBetween(
      Long routeId,
      int fromStepOrderInclusive,
      int toStepOrderExclusive,
      ApprovalStepStatus status) {
    return mapper.updateStepsStatusBetween(
        routeId, fromStepOrderInclusive, toStepOrderExclusive, status.name());
  }

  @Override
  public Optional<ApprovalStep> findCurrentStepByRouteId(Long routeId) {
    return Optional.ofNullable(mapper.findCurrentStepByRouteId(routeId)).map(this::toStep);
  }

  @Override
  public Optional<ApprovalStep> findStepByRouteIdAndOrder(Long routeId, int stepOrder) {
    return Optional.ofNullable(mapper.findStepByRouteIdAndOrder(routeId, stepOrder))
        .map(this::toStep);
  }

  @Override
  public Optional<ApprovalStep> findNextWaitingStep(Long routeId, int afterStepOrder) {
    return Optional.ofNullable(mapper.findNextWaitingStep(routeId, afterStepOrder))
        .map(this::toStep);
  }

  @Override
  public List<PendingApprovalRow> findPendingApprovals(
      List<Long> assigneeIds, ApprovalStepType approvalType, int offset, int limit) {
    return mapper.findPendingApprovals(assigneeIds, approvalType.name(), offset, limit).stream()
        .map(
            row ->
                new PendingApprovalRow(
                    row.stepId(),
                    row.applicationId(),
                    row.title(),
                    row.applicationTypeName(),
                    row.applicantName(),
                    row.stepOrder(),
                    row.assigneeId(),
                    row.createdAt()))
        .toList();
  }

  @Override
  public long countPendingApprovals(List<Long> assigneeIds, ApprovalStepType approvalType) {
    return mapper.countPendingApprovals(assigneeIds, approvalType.name());
  }

  @Override
  public List<PendingApprovalRow> findPendingApprovalsFiltered(
      List<Long> assigneeIds,
      ApprovalStepType approvalType,
      @Nullable Long applicationTypeId,
      @Nullable String applicantName,
      int offset,
      int limit) {
    return mapper
        .findPendingApprovalsFiltered(
            assigneeIds, approvalType.name(), applicationTypeId, applicantName, offset, limit)
        .stream()
        .map(
            row ->
                new PendingApprovalRow(
                    row.stepId(),
                    row.applicationId(),
                    row.title(),
                    row.applicationTypeName(),
                    row.applicantName(),
                    row.stepOrder(),
                    row.assigneeId(),
                    row.createdAt()))
        .toList();
  }

  @Override
  public long countPendingApprovalsFiltered(
      List<Long> assigneeIds,
      ApprovalStepType approvalType,
      @Nullable Long applicationTypeId,
      @Nullable String applicantName) {
    return mapper.countPendingApprovalsFiltered(
        assigneeIds, approvalType.name(), applicationTypeId, applicantName);
  }

  private ApprovalStep toStep(ApprovalStepRow row) {
    return new ApprovalStep(
        row.id(),
        row.approvalRouteId(),
        row.stepOrder(),
        row.assigneeId(),
        ApprovalStepType.valueOf(row.approvalType()),
        ApprovalStepStatus.valueOf(row.status()),
        row.createdAt(),
        row.updatedAt());
  }
}
