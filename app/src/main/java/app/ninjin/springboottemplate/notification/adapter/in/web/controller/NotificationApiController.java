package app.ninjin.springboottemplate.notification.adapter.in.web.controller;

import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
import app.ninjin.springboottemplate.notification.adapter.in.web.support.NotificationResponse;
import app.ninjin.springboottemplate.notification.application.port.in.NotificationCommandUseCase;
import app.ninjin.springboottemplate.notification.application.port.in.NotificationQueryUseCase;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationPage;
import app.ninjin.springboottemplate.notification.domain.NotificationNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 通知の REST API コントローラー。 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationApiController {

  private final NotificationQueryUseCase notificationQueryUseCase;
  private final NotificationCommandUseCase notificationCommandUseCase;
  private final AuthenticatedUserHolder authenticatedUserHolder;

  /**
   * 自分の通知一覧を取得する。
   *
   * @param page ページ番号（1始まり、デフォルト 1）
   * @param unreadOnly 未読のみフィルタ（省略時は全件）
   * @return 通知一覧レスポンス
   */
  @GetMapping
  NotificationListResponse list(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(required = false) @Nullable Boolean unreadOnly) {
    Long userId = resolveCurrentUserId();
    NotificationPage notificationPage = notificationQueryUseCase.list(userId, unreadOnly, page);
    List<NotificationResponse> items =
        notificationPage.items().stream().map(NotificationResponse::from).toList();
    return new NotificationListResponse(
        items,
        notificationPage.totalCount(),
        notificationPage.currentPage(),
        notificationPage.totalPages());
  }

  /**
   * 通知を既読にする。
   *
   * @param id 通知 ID
   * @return 204 No Content（成功時）、404（通知が見つからないか所有者でない場合）
   */
  @PutMapping("/{id}/read")
  ResponseEntity<Void> markAsRead(@PathVariable Long id) {
    Long userId = resolveCurrentUserId();
    try {
      notificationCommandUseCase.markAsRead(id, userId);
      return ResponseEntity.noContent().build();
    } catch (NotificationNotFoundException e) {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * 自分の全通知を既読にする。
   *
   * @return 204 No Content
   */
  @PutMapping("/read-all")
  ResponseEntity<Void> markAllAsRead() {
    Long userId = resolveCurrentUserId();
    notificationCommandUseCase.markAllAsRead(userId);
    return ResponseEntity.noContent().build();
  }

  /**
   * 未読通知件数を取得する。
   *
   * @return 未読件数
   */
  @GetMapping("/unread-count")
  UnreadCountResponse unreadCount() {
    Long userId = resolveCurrentUserId();
    long count = notificationQueryUseCase.countUnread(userId);
    return new UnreadCountResponse(count);
  }

  private Long resolveCurrentUserId() {
    String email = authenticatedUserHolder.getCurrentUserEmail();
    return notificationQueryUseCase.resolveUserId(email);
  }

  record NotificationListResponse(
      List<NotificationResponse> items, long totalCount, int currentPage, int totalPages) {}

  record UnreadCountResponse(long count) {}
}
