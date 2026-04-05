package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalPageDto;
import org.jspecify.annotations.Nullable;

/** 承認操作の参照系ユースケースを定義するインターフェース。 */
public interface ApprovalQueryUseCase {

  /**
   * 承認待ち一覧をページネーション付きで取得する（代理分を含む）。
   *
   * @param userId ユーザー ID
   * @param page ページ番号（1始まり）
   * @return ページネーション付き承認待ち一覧
   */
  default PendingApprovalPageDto listPendingApprovals(Long userId, int page) {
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
  PendingApprovalPageDto listPendingApprovals(
      Long userId, @Nullable Long applicationTypeId, @Nullable String applicantName, int page);

  /**
   * 回覧待ち一覧をページネーション付きで取得する（代理分を含む）。
   *
   * @param userId ユーザー ID
   * @param page ページ番号（1始まり）
   * @return ページネーション付き回覧待ち一覧
   */
  PendingApprovalPageDto listPendingCirculations(Long userId, int page);
}
