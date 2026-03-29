package app.ninjin.springboottemplate.application.application.port.out;

import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import java.util.List;
import java.util.Optional;

/** 承認ルートおよびステップの永続化を担う出力ポート。 */
public interface ApprovalRouteRepository {

  /**
   * 承認ルートを挿入し、生成された ID を返す。
   *
   * @param applicationId 申請 ID
   * @return 生成された承認ルート ID
   */
  Long insertRoute(Long applicationId);

  /**
   * 承認ステップを挿入し、生成された ID を返す。
   *
   * @param approvalRouteId 承認ルート ID
   * @param stepOrder ステップ順序
   * @param assigneeId 担当者のユーザー ID
   * @param approvalType 承認タイプ
   * @param status 初期ステータス
   * @return 生成された承認ステップ ID
   */
  Long insertStep(
      Long approvalRouteId,
      int stepOrder,
      Long assigneeId,
      ApprovalStepType approvalType,
      ApprovalStepStatus status);

  /**
   * 指定された申請の承認ルートを取得する。
   *
   * @param applicationId 申請 ID
   * @return 承認ルート（存在しない場合は空）
   */
  Optional<ApprovalRoute> findRouteByApplicationId(Long applicationId);

  /**
   * 指定された承認ルートのステップ一覧を取得する（step_order 昇順）。
   *
   * @param approvalRouteId 承認ルート ID
   * @return 承認ステップのリスト
   */
  List<ApprovalStep> findStepsByRouteId(Long approvalRouteId);
}
