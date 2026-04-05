package app.ninjin.springboottemplate.application.application.port.in.dto.approvals;

/**
 * 承認ステップのステータスを表す公開列挙型。
 *
 * <p>ドメイン型 {@code ApprovalStepStatus} と同じ値を保持する境界用 enum。
 */
public enum ApprovalStepStatusDto {
  WAITING,
  CURRENT,
  APPROVED,
  SENT_BACK,
  REJECTED,
  SKIPPED
}
