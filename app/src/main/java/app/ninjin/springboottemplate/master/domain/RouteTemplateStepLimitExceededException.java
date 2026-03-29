package app.ninjin.springboottemplate.master.domain;

/** ルートテンプレートステップ数が上限（20）を超えた場合にスローされる例外。 */
public class RouteTemplateStepLimitExceededException extends RuntimeException {

  public RouteTemplateStepLimitExceededException() {
    super("ステップは最大20件までです");
  }
}
