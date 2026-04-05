package app.ninjin.springboottemplate.application.application.port.in;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/** 承認操作に関するユースケースを定義するインターフェース。 */
public interface ApprovalUseCase {

  /**
   * 申請を承認する。現在のステップを APPROVED にし、次のステップに進める。
   *
   * @param applicationId 申請 ID
   * @param actorId 操作者のユーザー ID
   * @param proxyOriginalUserId 代理元のユーザー ID（代理承認でない場合は null）
   * @param comment コメント（任意）
   */
  void approve(
      Long applicationId,
      Long actorId,
      @Nullable Long proxyOriginalUserId,
      @Nullable String comment);

  /**
   * 申請を却下する。現在のステップと申請全体を REJECTED にする。
   *
   * @param applicationId 申請 ID
   * @param actorId 操作者のユーザー ID
   * @param proxyOriginalUserId 代理元のユーザー ID（代理承認でない場合は null）
   * @param comment コメント（必須）
   */
  void reject(Long applicationId, Long actorId, @Nullable Long proxyOriginalUserId, String comment);

  /**
   * 申請を差し戻す。指定ステップまで戻し、間のステップをリセットする。
   *
   * @param applicationId 申請 ID
   * @param actorId 操作者のユーザー ID
   * @param proxyOriginalUserId 代理元のユーザー ID（代理承認でない場合は null）
   * @param sendBackToStepOrder 差し戻し先ステップ順序（-1 の場合は申請者へ差し戻し）
   * @param comment コメント（必須）
   */
  void sendBack(
      Long applicationId,
      Long actorId,
      @Nullable Long proxyOriginalUserId,
      int sendBackToStepOrder,
      String comment);

  /**
   * 差し戻された申請を再申請する。フォーム値を更新し、全ステップを最初からやり直す。
   *
   * @param applicationId 申請 ID
   * @param applicantId 申請者のユーザー ID
   * @param title 申請タイトル
   * @param formValues フォーム入力値（フォームフィールド定義 ID → 値）
   */
  void resubmit(Long applicationId, Long applicantId, String title, Map<Long, String> formValues);

  /**
   * 回覧ステップを確認する。ステップを APPROVED にし、次のステップに進める。
   *
   * @param applicationId 申請 ID
   * @param actorId 操作者のユーザー ID
   * @param proxyOriginalUserId 代理元のユーザー ID（代理承認でない場合は null）
   */
  void circulate(Long applicationId, Long actorId, @Nullable Long proxyOriginalUserId);

  /**
   * 承認待ち一覧をページネーション付きで取得する（代理分を含む）。
   *
   * @param userId ユーザー ID
   * @param page ページ番号（1始まり）
   * @return ページネーション付き承認待ち一覧
   */
  default PendingApprovalPage listPendingApprovals(Long userId, int page) {
    return listPendingApprovals(userId, null, null, page);
  }

  /**
   * 承認待ち一覧をフィルタ・ページネーション付きで取得する（代理分を含む）。
   *
   * @param userId ユーザー ID
   * @param applicationTypeId 申請種別 ID（null の場合はフィルタなし）
   * @param applicantName 申請者名（部分一致、null の場合はフィルタなし）
   * @param page ページ番号（1始まり）
   * @return ページネーション付き承認待ち一覧
   */
  PendingApprovalPage listPendingApprovals(
      Long userId, @Nullable Long applicationTypeId, @Nullable String applicantName, int page);

  /**
   * 回覧待ち一覧をページネーション付きで取得する（代理分を含む）。
   *
   * @param userId ユーザー ID
   * @param page ページ番号（1始まり）
   * @return ページネーション付き回覧待ち一覧
   */
  PendingApprovalPage listPendingCirculations(Long userId, int page);

  /**
   * 承認待ち・回覧待ちサマリーを表す値オブジェクト。
   *
   * @param stepId 承認ステップ ID
   * @param applicationId 申請 ID
   * @param title 申請タイトル
   * @param applicationTypeName 申請種別名
   * @param applicantName 申請者名
   * @param stepOrder ステップ順序
   * @param isProxy 代理承認かどうか
   * @param originalAssigneeName 代理元の担当者名（代理でない場合は null）
   * @param createdAt 申請作成日時
   */
  record PendingApprovalSummary(
      Long stepId,
      Long applicationId,
      String title,
      String applicationTypeName,
      String applicantName,
      int stepOrder,
      boolean isProxy,
      @Nullable String originalAssigneeName,
      OffsetDateTime createdAt) {}

  /**
   * ページネーション付き承認待ち一覧を表す値オブジェクト。
   *
   * @param items 承認待ちサマリーのリスト
   * @param totalCount 全件数
   * @param currentPage 現在のページ番号（1始まり）
   * @param totalPages 全ページ数
   */
  record PendingApprovalPage(
      List<PendingApprovalSummary> items, long totalCount, int currentPage, int totalPages) {

    public PendingApprovalPage {
      items = List.copyOf(items);
    }
  }
}
