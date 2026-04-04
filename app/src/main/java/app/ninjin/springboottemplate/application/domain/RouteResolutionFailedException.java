package app.ninjin.springboottemplate.application.domain;

/** ルートテンプレートのステップを実ユーザーに解決できなかった場合にスローされる例外。 */
public class RouteResolutionFailedException extends RuntimeException {

  public RouteResolutionFailedException(int stepOrder, String stepType) {
    super("ステップの担当者を解決できません: ステップ順=" + stepOrder + ", 種別=" + stepType);
  }
}
