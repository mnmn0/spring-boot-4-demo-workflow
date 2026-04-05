package app.ninjin.springboottemplate.notification.application.port.in.dto;

/**
 * 通知種別の公開 DTO。ワークフローの各操作に対応する。
 *
 * <p>{@code notification.domain.NotificationType} と同名・同値を持ち、モジュール境界でのドメイン型漏洩を防ぐ。
 */
public enum NotificationTypeDto {
  APPROVAL_REQUEST,
  APPROVED,
  REJECTED,
  SENT_BACK,
  CIRCULATION,
  PROXY_APPROVED
}
