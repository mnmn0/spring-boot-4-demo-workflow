package app.ninjin.springboottemplate.notification.domain;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * 通知ドメインレコード。
 *
 * @param id 通知 ID
 * @param recipientUserId 受信者ユーザー ID
 * @param type 通知種別
 * @param applicationId 関連する申請 ID（存在しない場合は null）
 * @param title 通知タイトル
 * @param message 通知メッセージ
 * @param read 既読フラグ
 * @param createdAt 作成日時
 */
public record Notification(
    Long id,
    Long recipientUserId,
    NotificationType type,
    @Nullable Long applicationId,
    String title,
    String message,
    boolean read,
    OffsetDateTime createdAt) {}
