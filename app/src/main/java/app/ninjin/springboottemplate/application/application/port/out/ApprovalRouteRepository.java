package app.ninjin.springboottemplate.application.application.port.out;

import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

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

  /**
   * 指定された承認ステップのステータスを更新する。
   *
   * @param stepId 承認ステップ ID
   * @param status 新しいステータス
   * @return 更新件数
   */
  int updateStepStatus(Long stepId, ApprovalStepStatus status);

  /**
   * 指定された承認ルート内で、ステップ順序の範囲内のステップのステータスを一括更新する。
   *
   * @param routeId 承認ルート ID
   * @param fromStepOrderInclusive 開始ステップ順序（含む）
   * @param toStepOrderExclusive 終了ステップ順序（含まない）
   * @param status 新しいステータス
   * @return 更新件数
   */
  int updateStepsStatusBetween(
      Long routeId,
      int fromStepOrderInclusive,
      int toStepOrderExclusive,
      ApprovalStepStatus status);

  /**
   * 指定された承認ルートの CURRENT ステータスのステップを取得する。
   *
   * @param routeId 承認ルート ID
   * @return CURRENT ステップ（存在しない場合は空）
   */
  Optional<ApprovalStep> findCurrentStepByRouteId(Long routeId);

  /**
   * 指定された承認ルート内で、指定ステップ順序のステップを取得する。
   *
   * @param routeId 承認ルート ID
   * @param stepOrder ステップ順序
   * @return 承認ステップ（存在しない場合は空）
   */
  Optional<ApprovalStep> findStepByRouteIdAndOrder(Long routeId, int stepOrder);

  /**
   * 指定された承認ルート内で、指定ステップ順序より後の最初の WAITING ステップを取得する。
   *
   * @param routeId 承認ルート ID
   * @param afterStepOrder このステップ順序より後のステップを検索
   * @return 次の WAITING ステップ（存在しない場合は空）
   */
  Optional<ApprovalStep> findNextWaitingStep(Long routeId, int afterStepOrder);

  /**
   * 指定された担当者が CURRENT ステータスの承認ステップを持つ申請一覧を取得する。
   *
   * @param assigneeIds 担当者のユーザー ID リスト
   * @param approvalType 承認タイプでフィルタ
   * @param offset オフセット
   * @param limit 取得件数
   * @return 承認待ちサマリー行のリスト
   */
  List<PendingApprovalRow> findPendingApprovals(
      List<Long> assigneeIds, ApprovalStepType approvalType, int offset, int limit);

  /**
   * 指定された担当者が CURRENT ステータスの承認ステップを持つ申請件数を取得する。
   *
   * @param assigneeIds 担当者のユーザー ID リスト
   * @param approvalType 承認タイプでフィルタ
   * @return 件数
   */
  long countPendingApprovals(List<Long> assigneeIds, ApprovalStepType approvalType);

  /**
   * 承認待ち一覧をフィルタ付きで取得する。
   *
   * @param assigneeIds 担当者のユーザー ID リスト
   * @param approvalType 承認タイプでフィルタ
   * @param applicationTypeId 申請種別 ID（null の場合はフィルタなし）
   * @param applicantName 申請者名（部分一致、null の場合はフィルタなし）
   * @param offset オフセット
   * @param limit 取得件数
   * @return 承認待ちサマリー行のリスト
   */
  List<PendingApprovalRow> findPendingApprovalsFiltered(
      List<Long> assigneeIds,
      ApprovalStepType approvalType,
      @Nullable Long applicationTypeId,
      @Nullable String applicantName,
      int offset,
      int limit);

  /**
   * 承認待ち件数をフィルタ付きで取得する。
   *
   * @param assigneeIds 担当者のユーザー ID リスト
   * @param approvalType 承認タイプでフィルタ
   * @param applicationTypeId 申請種別 ID（null の場合はフィルタなし）
   * @param applicantName 申請者名（部分一致、null の場合はフィルタなし）
   * @return 件数
   */
  long countPendingApprovalsFiltered(
      List<Long> assigneeIds,
      ApprovalStepType approvalType,
      @Nullable Long applicationTypeId,
      @Nullable String applicantName);

  /**
   * 承認待ち一覧の行レコード。
   *
   * @param stepId 承認ステップ ID
   * @param applicationId 申請 ID
   * @param title 申請タイトル
   * @param applicationTypeName 申請種別名
   * @param applicantName 申請者名
   * @param stepOrder ステップ順序
   * @param assigneeId 担当者のユーザー ID
   * @param createdAt 申請作成日時
   */
  record PendingApprovalRow(
      Long stepId,
      Long applicationId,
      String title,
      String applicationTypeName,
      String applicantName,
      int stepOrder,
      Long assigneeId,
      java.time.OffsetDateTime createdAt) {}
}
