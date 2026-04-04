package app.ninjin.springboottemplate.application.application.event;

/**
 * 申請差し戻しイベント。申請が差し戻された時に発行される。
 *
 * @param applicationId 申請 ID
 * @param applicationTitle 申請タイトル
 * @param actorName 差し戻しを行ったユーザー名
 * @param recipientUserId 通知先ユーザー ID（申請者または差し戻し先の承認者）
 */
public record ApplicationSentBackEvent(
    Long applicationId, String applicationTitle, String actorName, Long recipientUserId) {}
