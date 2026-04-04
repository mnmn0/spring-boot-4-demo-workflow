package app.ninjin.springboottemplate.application.application.event;

/**
 * 申請承認完了イベント。全ステップの承認が完了した時に発行される。
 *
 * @param applicationId 申請 ID
 * @param applicationTitle 申請タイトル
 * @param recipientUserId 通知先ユーザー ID（申請者）
 */
public record ApplicationApprovedEvent(
    Long applicationId, String applicationTitle, Long recipientUserId) {}
