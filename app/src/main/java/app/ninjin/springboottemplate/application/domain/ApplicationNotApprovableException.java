package app.ninjin.springboottemplate.application.domain;

/** 承認操作できない状態の申請に対して操作を試みた場合にスローされる例外。 */
public class ApplicationNotApprovableException extends RuntimeException {

  public ApplicationNotApprovableException(Long applicationId) {
    super("この申請は承認操作できる状態ではありません: ID=" + applicationId);
  }
}
