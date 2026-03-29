package app.ninjin.springboottemplate.application.domain;

/** 代理承認設定の期間が既存の設定と重複する場合にスローされる例外。 */
public class ProxyApprovalOverlapException extends RuntimeException {

  public ProxyApprovalOverlapException() {
    super("指定された期間は既存の代理承認設定と重複しています");
  }
}
