package app.ninjin.springboottemplate.application.domain;

/** 差し戻し先のステップが不正な場合にスローされる例外。 */
public class InvalidSendBackTargetException extends RuntimeException {

  public InvalidSendBackTargetException(int sendBackToStepOrder) {
    super("指定された差し戻し先のステップが存在しません: stepOrder=" + sendBackToStepOrder);
  }
}
