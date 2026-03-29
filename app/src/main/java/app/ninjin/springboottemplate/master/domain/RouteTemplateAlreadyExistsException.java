package app.ninjin.springboottemplate.master.domain;

/** 指定された申請種別に既にルートテンプレートが存在する場合にスローされる例外。 */
public class RouteTemplateAlreadyExistsException extends RuntimeException {

  /**
   * @param applicationTypeId 申請種別 ID
   */
  public RouteTemplateAlreadyExistsException(Long applicationTypeId) {
    super("ルートテンプレートは既に存在します: applicationTypeId=" + applicationTypeId);
  }
}
