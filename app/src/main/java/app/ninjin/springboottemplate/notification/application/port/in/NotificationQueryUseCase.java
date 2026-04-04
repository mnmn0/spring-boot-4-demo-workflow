package app.ninjin.springboottemplate.notification.application.port.in;

import app.ninjin.springboottemplate.notification.domain.NotificationType;
import java.time.OffsetDateTime;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * 通知の参照系ユースケースを定義するインターフェース。
 *
 * <p>通知一覧の取得、未読件数の取得を扱う。
 */
public interface NotificationQueryUseCase {

  /**
   * 指定ユーザーの通知一覧をページネーション付きで取得する。
   *
   * @param userId ユーザー ID
   * @param unreadOnly 未読のみフィルタ（null の場合は全件）
   * @param page ページ番号（1始まり）
   * @return ページネーション付き通知一覧
   */
  NotificationPage list(Long userId, @Nullable Boolean unreadOnly, int page);

  /**
   * 指定ユーザーの未読通知件数を取得する。
   *
   * @param userId ユーザー ID
   * @return 未読件数
   */
  long countUnread(Long userId);

  /**
   * メールアドレスからユーザー ID を解決する。
   *
   * @param email メールアドレス
   * @return ユーザー ID
   * @throws IllegalStateException ユーザーが見つからない場合
   */
  Long resolveUserId(String email);

  /**
   * ページネーション付き通知一覧。
   *
   * @param items 通知サマリーのリスト
   * @param totalCount 全件数
   * @param currentPage 現在のページ番号（1始まり）
   * @param totalPages 全ページ数
   */
  record NotificationPage(
      List<NotificationSummary> items, long totalCount, int currentPage, int totalPages) {}

  /**
   * 通知サマリー。
   *
   * @param id 通知 ID
   * @param type 通知種別
   * @param applicationId 関連する申請 ID
   * @param title 通知タイトル
   * @param message 通知メッセージ
   * @param read 既読フラグ
   * @param createdAt 作成日時
   */
  record NotificationSummary(
      Long id,
      NotificationType type,
      @Nullable Long applicationId,
      String title,
      String message,
      boolean read,
      OffsetDateTime createdAt) {}
}
