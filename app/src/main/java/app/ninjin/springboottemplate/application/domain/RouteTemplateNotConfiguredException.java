package app.ninjin.springboottemplate.application.domain;

/** 申請種別にルートテンプレートが設定されていない場合にスローされる例外。 */
public class RouteTemplateNotConfiguredException extends RuntimeException {

  public RouteTemplateNotConfiguredException(Long applicationTypeId) {
    super("ルートテンプレートが設定されていません: 申請種別ID=" + applicationTypeId);
  }
}
