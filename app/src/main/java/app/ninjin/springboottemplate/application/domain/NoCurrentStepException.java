package app.ninjin.springboottemplate.application.domain;

/** 承認中のステップが見つからない場合にスローされる例外。 */
public class NoCurrentStepException extends RuntimeException {

  public NoCurrentStepException(Long applicationId) {
    super("承認中のステップが見つかりません: applicationId=" + applicationId);
  }
}
