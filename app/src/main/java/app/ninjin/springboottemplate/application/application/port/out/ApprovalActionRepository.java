package app.ninjin.springboottemplate.application.application.port.out;

import app.ninjin.springboottemplate.application.domain.ApprovalAction;
import app.ninjin.springboottemplate.application.domain.ApprovalActionType;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** 承認操作履歴の永続化を担う出力ポート。 */
public interface ApprovalActionRepository {

  /**
   * 承認操作を記録する。
   *
   * @param approvalStepId 承認ステップ ID
   * @param actorUserId 操作者のユーザー ID
   * @param proxyUserId 代理元のユーザー ID（代理承認でない場合は null）
   * @param actionType 操作種別
   * @param comment コメント
   * @param sendBackToStepOrder 差し戻し先ステップ順序（SEND_BACK の場合のみ）
   * @return 生成された承認操作 ID
   */
  Long insert(
      Long approvalStepId,
      Long actorUserId,
      @Nullable Long proxyUserId,
      ApprovalActionType actionType,
      @Nullable String comment,
      @Nullable Integer sendBackToStepOrder);

  /**
   * 指定された承認ステップの操作履歴を取得する。
   *
   * @param approvalStepId 承認ステップ ID
   * @return 操作履歴のリスト（acted_at 昇順）
   */
  List<ApprovalAction> findByApprovalStepId(Long approvalStepId);
}
