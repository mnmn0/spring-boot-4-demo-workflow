package app.ninjin.springboottemplate.application.domain;

/** 代理承認の循環設定（A→B→C のような多段委任）が検出された場合にスローされる例外。 */
public class CircularProxyException extends RuntimeException {

  public CircularProxyException() {
    super("代理の多段委任は設定できません");
  }
}
