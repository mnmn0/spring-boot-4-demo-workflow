package app.ninjin.springboottemplate.notification.application;

import app.ninjin.springboottemplate.notification.application.port.in.NotificationQueryUseCase;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationPage;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationSummary;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationTypeDto;
import app.ninjin.springboottemplate.notification.application.port.out.NotificationRepository;
import app.ninjin.springboottemplate.notification.application.port.out.NotificationUserReferenceRepository;
import app.ninjin.springboottemplate.notification.domain.Notification;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 通知の参照系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class NotificationQueryService implements NotificationQueryUseCase {

  private static final int PAGE_SIZE = 20;

  private final NotificationRepository notificationRepository;
  private final NotificationUserReferenceRepository userReferenceRepository;

  @Override
  public NotificationPage list(Long userId, @Nullable Boolean unreadOnly, int page) {
    int safePage = Math.max(1, page);
    int offset = (safePage - 1) * PAGE_SIZE;

    List<Notification> notifications =
        notificationRepository.findByRecipientUserId(userId, unreadOnly, offset, PAGE_SIZE);
    long totalCount = notificationRepository.countByRecipientUserId(userId, unreadOnly);
    int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / PAGE_SIZE));

    List<NotificationSummary> items =
        notifications.stream()
            .map(
                n ->
                    new NotificationSummary(
                        n.id(),
                        NotificationTypeDto.valueOf(n.type().name()),
                        n.applicationId(),
                        n.title(),
                        n.message(),
                        n.read(),
                        n.createdAt()))
            .toList();

    return new NotificationPage(items, totalCount, safePage, totalPages);
  }

  @Override
  public long countUnread(Long userId) {
    return notificationRepository.countByRecipientUserId(userId, true);
  }

  @Override
  public Long resolveUserId(String email) {
    return userReferenceRepository
        .findUserIdByEmail(email)
        .orElseThrow(() -> new IllegalStateException("ログインユーザーが見つかりません: " + email));
  }
}
