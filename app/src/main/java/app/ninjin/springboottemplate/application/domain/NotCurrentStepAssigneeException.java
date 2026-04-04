package app.ninjin.springboottemplate.application.domain;

/** 現在のステップの担当者でないユーザーが承認操作を試みた場合にスローされる例外。 */
public class NotCurrentStepAssigneeException extends RuntimeException {

  public NotCurrentStepAssigneeException(Long applicationId, Long actorId) {
    super("承認権限がありません: applicationId=" + applicationId + ", actorId=" + actorId);
  }
}
