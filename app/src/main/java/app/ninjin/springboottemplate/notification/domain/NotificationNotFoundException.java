package app.ninjin.springboottemplate.notification.domain;

/** 通知が見つからない場合にスローされる例外。 */
public class NotificationNotFoundException extends RuntimeException {

  public NotificationNotFoundException(Long notificationId) {
    super("通知が見つかりません: ID=" + notificationId);
  }
}
