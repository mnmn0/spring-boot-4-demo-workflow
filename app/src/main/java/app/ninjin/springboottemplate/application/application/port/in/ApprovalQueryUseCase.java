package app.ninjin.springboottemplate.application.application.port.in;

import java.time.OffsetDateTime;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** 承認の参照系ユースケースを定義するインターフェース。 */
public interface ApprovalQueryUseCase {

  /**
   * 承認待ち一覧をページネーション付きで取得する（代理分を含む）。
   *
   * @param userId ユーザー ID
   * @param page ページ番号（1始まり）
   * @return ページネーション付き承認待ち一覧
   */
  PendingApprovalPage listPendingApprovals(Long userId, int page);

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
