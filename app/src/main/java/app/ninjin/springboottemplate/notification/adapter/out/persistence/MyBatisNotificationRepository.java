package app.ninjin.springboottemplate.notification.adapter.out.persistence;

import app.ninjin.springboottemplate.notification.application.port.out.NotificationRepository;
import app.ninjin.springboottemplate.notification.domain.Notification;
import app.ninjin.springboottemplate.notification.domain.NotificationType;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;

/** {@link NotificationRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisNotificationRepository implements NotificationRepository {

  private final NotificationMapper mapper;

  @Override
  public Long insert(
      Long recipientUserId,
      NotificationType type,
      @Nullable Long applicationId,
      String title,
      String message) {
    return mapper.insert(recipientUserId, type.name(), applicationId, title, message);
  }

  @Override
  public Optional<Notification> findById(Long id) {
    return Optional.ofNullable(mapper.findById(id));
  }

  @Override
  public List<Notification> findByRecipientUserId(
      Long userId, @Nullable Boolean unreadOnly, int offset, int limit) {
    return mapper.findByRecipientUserId(userId, unreadOnly, offset, limit);
  }

  @Override
  public long countByRecipientUserId(Long userId, @Nullable Boolean unreadOnly) {
    return mapper.countByRecipientUserId(userId, unreadOnly);
  }

  @Override
  public void markAsRead(Long notificationId) {
    mapper.markAsRead(notificationId);
  }

  @Override
  public void markAllAsRead(Long userId) {
    mapper.markAllAsRead(userId);
  }
}
