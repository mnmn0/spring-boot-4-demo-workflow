package app.ninjin.springboottemplate.application.application.event;

/**
 * 申請却下イベント。申請が却下された時に発行される。
 *
 * @param applicationId 申請 ID
 * @param applicationTitle 申請タイトル
 * @param recipientUserId 通知先ユーザー ID（申請者）
 */
public record ApplicationRejectedEvent(
    Long applicationId, String applicationTitle, Long recipientUserId) {}
