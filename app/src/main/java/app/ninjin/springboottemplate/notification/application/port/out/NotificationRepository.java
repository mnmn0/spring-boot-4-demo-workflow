package app.ninjin.springboottemplate.notification.application.port.out;

import app.ninjin.springboottemplate.notification.domain.Notification;
import app.ninjin.springboottemplate.notification.domain.NotificationType;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** 通知の永続化を担う出力ポート。 */
public interface NotificationRepository {

  /**
   * 通知を挿入する。
   *
   * @return 生成された通知 ID
   */
  Long insert(
      Long recipientUserId,
      NotificationType type,
      @Nullable Long applicationId,
      String title,
      String message);

  /** ID で通知を取得する。 */
  Optional<Notification> findById(Long id);

  /** ユーザーの通知一覧を取得する。 */
  List<Notification> findByRecipientUserId(
      Long userId, @Nullable Boolean unreadOnly, int offset, int limit);

  /** ユーザーの通知件数を取得する。 */
  long countByRecipientUserId(Long userId, @Nullable Boolean unreadOnly);

  /** 通知を既読にする。 */
  void markAsRead(Long notificationId);

  /** ユーザーの全通知を既読にする。 */
  void markAllAsRead(Long userId);
}
