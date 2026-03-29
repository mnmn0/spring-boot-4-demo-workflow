package app.ninjin.springboottemplate.application.domain;

/** 代理承認設定が見つからない場合にスローされる例外。 */
public class ProxyApprovalNotFoundException extends RuntimeException {

  public ProxyApprovalNotFoundException(Long id) {
    super("代理承認設定が見つかりません: ID=" + id);
  }
}
