package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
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
