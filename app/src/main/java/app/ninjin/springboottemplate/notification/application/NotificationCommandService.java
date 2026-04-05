package app.ninjin.springboottemplate.notification.application;

import app.ninjin.springboottemplate.notification.application.port.in.NotificationCommandUseCase;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationTypeDto;
import app.ninjin.springboottemplate.notification.application.port.out.NotificationRepository;
import app.ninjin.springboottemplate.notification.domain.Notification;
import app.ninjin.springboottemplate.notification.domain.NotificationNotFoundException;
import app.ninjin.springboottemplate.notification.domain.NotificationType;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 通知の更新系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class NotificationCommandService implements NotificationCommandUseCase {

  private final NotificationRepository notificationRepository;

  @Override
  public void create(
      Long recipientUserId,
      NotificationTypeDto type,
      @Nullable Long applicationId,
      String title,
      String message) {
    notificationRepository.insert(
        recipientUserId, NotificationType.valueOf(type.name()), applicationId, title, message);
  }

  @Override
  public void markAsRead(Long notificationId, Long currentUserId) {
    Notification notification =
        notificationRepository
            .findById(notificationId)
            .orElseThrow(() -> new NotificationNotFoundException(notificationId));

    if (!notification.recipientUserId().equals(currentUserId)) {
      throw new NotificationNotFoundException(notificationId);
    }

    notificationRepository.markAsRead(notificationId);
  }

  @Override
  public void markAllAsRead(Long userId) {
    notificationRepository.markAllAsRead(userId);
  }
}
