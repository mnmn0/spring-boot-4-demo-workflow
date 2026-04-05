package app.ninjin.springboottemplate.application.domain;

/** 申請の所有者でないユーザーが申請を操作しようとした場合にスローされる例外。 */
public class NotApplicationOwnerException extends RuntimeException {

  public NotApplicationOwnerException(Long applicationId, Long actorId) {
    super("この申請を操作する権限がありません: applicationId=" + applicationId + ", actorId=" + actorId);
  }
}
