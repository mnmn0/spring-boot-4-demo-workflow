package app.ninjin.springboottemplate.notification.application.port.in.dto;

import app.ninjin.springboottemplate.notification.domain.NotificationType;
import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * 通知サマリー。
 *
 * @param id 通知 ID
 * @param type 通知種別
 * @param applicationId 関連する申請 ID
 * @param title 通知タイトル
 * @param message 通知メッセージ
 * @param read 既読フラグ
 * @param createdAt 作成日時
 */
public record NotificationSummary(
    Long id,
    NotificationType type,
    @Nullable Long applicationId,
    String title,
    String message,
    boolean read,
    OffsetDateTime createdAt) {}
