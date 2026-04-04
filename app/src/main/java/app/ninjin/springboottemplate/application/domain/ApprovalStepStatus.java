package app.ninjin.springboottemplate.application.domain;

/** 承認ステップのステータスを表す列挙型。 */
public enum ApprovalStepStatus {
  WAITING,
  CURRENT,
  APPROVED,
  SENT_BACK,
  REJECTED,
  SKIPPED
}
