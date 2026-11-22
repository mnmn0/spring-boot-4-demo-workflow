package app.ninjin.springboottemplate.notification.adapter.in.web.support;

import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationSummary;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationTypeDto;
import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * 通知 API レスポンス DTO。
 *
 * @param id 通知 ID
 * @param type 通知種別
 * @param applicationId 関連する申請 ID
 * @param title 通知タイトル
 * @param message 通知メッセージ
 * @param read 既読フラグ
 * @param createdAt 作成日時
 */
public record NotificationResponse(
    Long id,
    NotificationTypeDto type,
    @Nullable Long applicationId,
    String title,
    String message,
    boolean read,
    OffsetDateTime createdAt) {

  public static NotificationResponse from(NotificationSummary summary) {
    return new NotificationResponse(
        summary.id(),
        summary.type(),
        summary.applicationId(),
        summary.title(),
        summary.message(),
        summary.read(),
        summary.createdAt());
  }
}
