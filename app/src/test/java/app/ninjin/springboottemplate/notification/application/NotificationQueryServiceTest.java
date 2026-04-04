package app.ninjin.springboottemplate.notification.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.notification.application.port.in.NotificationQueryUseCase.NotificationPage;
import app.ninjin.springboottemplate.notification.application.port.out.NotificationRepository;
import app.ninjin.springboottemplate.notification.application.port.out.NotificationUserReferenceRepository;
import app.ninjin.springboottemplate.notification.domain.Notification;
import app.ninjin.springboottemplate.notification.domain.NotificationType;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationQueryServiceTest {

  @Mock NotificationRepository notificationRepository;
  @Mock NotificationUserReferenceRepository userReferenceRepository;

  @InjectMocks NotificationQueryService notificationQueryService;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private Notification notification(Long id) {
    return new Notification(
        id, 1L, NotificationType.APPROVED, 10L, "テスト通知", "テストメッセージ", false, NOW);
  }

  // ---------- list ----------

  @Test
  @DisplayName("通知一覧をページネーション付きで取得できること")
  void list_returns_paginated_notifications() {
    given(notificationRepository.findByRecipientUserId(1L, null, 0, 20))
        .willReturn(List.of(notification(1L), notification(2L)));
    given(notificationRepository.countByRecipientUserId(1L, null)).willReturn(2L);

    NotificationPage page = notificationQueryService.list(1L, null, 1);

    assertThat(page.items()).hasSize(2);
    assertThat(page.totalCount()).isEqualTo(2);
    assertThat(page.currentPage()).isEqualTo(1);
    assertThat(page.totalPages()).isEqualTo(1);
  }

  @Test
  @DisplayName("未読のみフィルタで取得できること")
  void list_filters_unread_only() {
    given(notificationRepository.findByRecipientUserId(1L, true, 0, 20))
        .willReturn(List.of(notification(1L)));
    given(notificationRepository.countByRecipientUserId(1L, true)).willReturn(1L);

    NotificationPage page = notificationQueryService.list(1L, true, 1);

    assertThat(page.items()).hasSize(1);
    assertThat(page.totalCount()).isEqualTo(1);
  }

  @Test
  @DisplayName("ページ番号が0以下の場合、1ページ目として扱うこと")
  void list_clamps_page_to_minimum_1() {
    given(notificationRepository.findByRecipientUserId(1L, null, 0, 20)).willReturn(List.of());
    given(notificationRepository.countByRecipientUserId(1L, null)).willReturn(0L);

    NotificationPage page = notificationQueryService.list(1L, null, 0);

    assertThat(page.currentPage()).isEqualTo(1);
    assertThat(page.totalPages()).isEqualTo(1);
  }

  // ---------- countUnread ----------

  @Test
  @DisplayName("未読件数を取得できること")
  void countUnread_returns_count() {
    given(notificationRepository.countByRecipientUserId(1L, true)).willReturn(5L);

    assertThat(notificationQueryService.countUnread(1L)).isEqualTo(5);
  }
}
