package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.ApprovalActionRepository;
import app.ninjin.springboottemplate.application.domain.ApprovalAction;
import app.ninjin.springboottemplate.application.domain.ApprovalActionType;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;

/** {@link ApprovalActionRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisApprovalActionRepository implements ApprovalActionRepository {

  private final ApprovalActionMapper mapper;

  @Override
  public Long insert(
      Long approvalStepId,
      Long actorUserId,
      @Nullable Long proxyUserId,
      ApprovalActionType actionType,
      @Nullable String comment,
      @Nullable Integer sendBackToStepOrder) {
    return mapper.insert(
        approvalStepId, actorUserId, proxyUserId, actionType.name(), comment, sendBackToStepOrder);
  }

  @Override
  public List<ApprovalAction> findByApprovalStepId(Long approvalStepId) {
    return mapper.findByApprovalStepId(approvalStepId).stream().map(this::toAction).toList();
  }

  @Override
  public List<ApprovalActionSummary> findByApplicationId(Long applicationId) {
    return mapper.findByApplicationId(applicationId).stream().map(this::toSummary).toList();
  }

  private ApprovalActionSummary toSummary(ApprovalActionSummaryRow row) {
    return new ApprovalActionSummary(
        row.stepOrder(),
        row.actorName(),
        ApprovalActionType.valueOf(row.actionType()),
        row.comment(),
        row.actedAt());
  }

  private ApprovalAction toAction(ApprovalActionRow row) {
    return new ApprovalAction(
        row.id(),
        row.approvalStepId(),
        row.actorUserId(),
        row.proxyUserId(),
        ApprovalActionType.valueOf(row.actionType()),
        row.comment(),
        row.sendBackToStepOrder(),
        row.actedAt());
  }
}
