package app.ninjin.springboottemplate.master.domain;

/** 指定された申請種別のルートテンプレートが見つからない場合にスローされる例外。 */
public class RouteTemplateNotFoundException extends RuntimeException {

  /**
   * @param applicationTypeId 申請種別 ID
   */
  public RouteTemplateNotFoundException(Long applicationTypeId) {
    super("ルートテンプレートが見つかりません: applicationTypeId=" + applicationTypeId);
  }
}
