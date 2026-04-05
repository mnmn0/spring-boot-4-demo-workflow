package app.ninjin.springboottemplate.notification.application.port.in;

import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationTypeDto;
import org.jspecify.annotations.Nullable;

/**
 * 通知の更新系ユースケースを定義するインターフェース。
 *
 * <p>通知の作成、既読化を扱う。
 */
public interface NotificationCommandUseCase {

  /**
   * 通知を作成する。
   *
   * @param recipientUserId 受信者ユーザー ID
   * @param type 通知種別
   * @param applicationId 関連する申請 ID（存在しない場合は null）
   * @param title 通知タイトル
   * @param message 通知メッセージ
   */
  void create(
      Long recipientUserId,
      NotificationTypeDto type,
      @Nullable Long applicationId,
      String title,
      String message);

  /**
   * 通知を既読にする。
   *
   * @param notificationId 通知 ID
   * @param currentUserId 現在のユーザー ID（所有者チェック用）
   * @throws app.ninjin.springboottemplate.notification.domain.NotificationNotFoundException
   *     通知が見つからないか所有者でない場合
   */
  void markAsRead(Long notificationId, Long currentUserId);

  /**
   * 指定ユーザーの全通知を既読にする。
   *
   * @param userId ユーザー ID
   */
  void markAllAsRead(Long userId);
}
