package app.ninjin.springboottemplate.application.domain;

/** 申請のステータスを表す列挙型。 */
public enum ApplicationStatus {
  DRAFT,
  IN_PROGRESS,
  APPROVED,
  REJECTED,
  SENT_BACK
}
