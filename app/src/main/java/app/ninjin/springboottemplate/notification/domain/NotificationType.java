package app.ninjin.springboottemplate.notification.domain;

/** 通知種別。ワークフローの各操作に対応する。 */
public enum NotificationType {
  APPROVAL_REQUEST,
  APPROVED,
  REJECTED,
  SENT_BACK,
  CIRCULATION,
  PROXY_APPROVED
}
