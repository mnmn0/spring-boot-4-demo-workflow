package app.ninjin.springboottemplate.notification.application;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationTypeDto;
import app.ninjin.springboottemplate.notification.application.port.out.NotificationRepository;
import app.ninjin.springboottemplate.notification.domain.Notification;
import app.ninjin.springboottemplate.notification.domain.NotificationNotFoundException;
import app.ninjin.springboottemplate.notification.domain.NotificationType;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationCommandServiceTest {

  @Mock NotificationRepository notificationRepository;

  @InjectMocks NotificationCommandService notificationCommandService;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private Notification notification(Long id, Long recipientUserId) {
    return new Notification(
        id, recipientUserId, NotificationType.APPROVED, 1L, "テスト通知", "テストメッセージ", false, NOW);
  }

  // ---------- create ----------

  @Test
  @DisplayName("通知を作成してリポジトリに保存すること")
  void create_inserts_notification() {
    notificationCommandService.create(1L, NotificationTypeDto.APPROVED, 10L, "タイトル", "メッセージ");

    then(notificationRepository)
        .should()
        .insert(1L, NotificationType.APPROVED, 10L, "タイトル", "メッセージ");
  }

  // ---------- markAsRead ----------

  @Test
  @DisplayName("自分の通知を既読にできること")
  void markAsRead_succeeds_for_owner() {
    given(notificationRepository.findById(1L)).willReturn(Optional.of(notification(1L, 100L)));

    notificationCommandService.markAsRead(1L, 100L);

    then(notificationRepository).should().markAsRead(1L);
  }

  @Test
  @DisplayName("他人の通知を既読にしようとすると例外をスローすること")
  void markAsRead_throws_when_not_owner() {
    given(notificationRepository.findById(1L)).willReturn(Optional.of(notification(1L, 100L)));

    assertThatThrownBy(() -> notificationCommandService.markAsRead(1L, 999L))
        .isInstanceOf(NotificationNotFoundException.class);
  }

  @Test
  @DisplayName("存在しない通知を既読にしようとすると例外をスローすること")
  void markAsRead_throws_when_not_found() {
    given(notificationRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> notificationCommandService.markAsRead(99L, 1L))
        .isInstanceOf(NotificationNotFoundException.class);
  }

  // ---------- markAllAsRead ----------

  @Test
  @DisplayName("全通知を既読にできること")
  void markAllAsRead_delegates_to_repository() {
    notificationCommandService.markAllAsRead(100L);

    then(notificationRepository).should().markAllAsRead(100L);
  }
}
