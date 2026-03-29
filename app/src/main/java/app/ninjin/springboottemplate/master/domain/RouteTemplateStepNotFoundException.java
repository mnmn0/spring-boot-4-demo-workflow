package app.ninjin.springboottemplate.master.domain;

/** 指定された ID のルートテンプレートステップが見つからない場合にスローされる例外。 */
public class RouteTemplateStepNotFoundException extends RuntimeException {

  /**
   * @param id ルートテンプレートステップ ID
   */
  public RouteTemplateStepNotFoundException(Long id) {
    super("ルートテンプレートステップが見つかりません: id=" + id);
  }
}
