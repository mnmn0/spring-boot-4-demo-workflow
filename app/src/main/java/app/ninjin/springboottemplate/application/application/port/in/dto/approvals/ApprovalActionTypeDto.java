package app.ninjin.springboottemplate.application.application.port.in.dto.approvals;

/**
 * 承認操作の種類を表す公開列挙型。
 *
 * <p>ドメイン型 {@code ApprovalActionType} と同じ値を保持する境界用 enum。
 */
public enum ApprovalActionTypeDto {
  APPROVE,
  REJECT,
  SEND_BACK,
  CIRCULATE
}
