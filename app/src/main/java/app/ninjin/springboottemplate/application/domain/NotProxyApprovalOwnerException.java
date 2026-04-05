package app.ninjin.springboottemplate.application.domain;

import org.jspecify.annotations.Nullable;

/** 代理承認設定の所有者でないユーザーが代理承認設定を操作しようとした場合にスローされる例外。 */
public class NotProxyApprovalOwnerException extends RuntimeException {

  public NotProxyApprovalOwnerException(@Nullable Long proxyApprovalId, Long actorId) {
    super("この代理承認設定を操作する権限がありません: proxyApprovalId=" + proxyApprovalId + ", actorId=" + actorId);
  }
}
