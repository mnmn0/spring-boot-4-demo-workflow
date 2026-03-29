package app.ninjin.springboottemplate.application.domain;

/** 下書き状態でない申請に対して操作しようとした場合にスローされる例外。 */
public class ApplicationNotInDraftException extends RuntimeException {

  public ApplicationNotInDraftException(Long applicationId) {
    super("申請は下書き状態ではありません: ID=" + applicationId);
  }
}
