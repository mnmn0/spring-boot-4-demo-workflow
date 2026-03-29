package app.ninjin.springboottemplate.application.domain;

/** 差し戻し状態でない申請に対して再申請を試みた場合にスローされる例外。 */
public class ApplicationNotSentBackException extends RuntimeException {

  public ApplicationNotSentBackException(Long applicationId) {
    super("この申請は差し戻し状態ではありません: ID=" + applicationId);
  }
}
