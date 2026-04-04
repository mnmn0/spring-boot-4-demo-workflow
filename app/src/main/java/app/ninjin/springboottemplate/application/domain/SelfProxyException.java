package app.ninjin.springboottemplate.application.domain;

/** 自分自身を代理者に設定しようとした場合にスローされる例外。 */
public class SelfProxyException extends RuntimeException {

  public SelfProxyException() {
    super("自分自身を代理者に設定することはできません");
  }
}
