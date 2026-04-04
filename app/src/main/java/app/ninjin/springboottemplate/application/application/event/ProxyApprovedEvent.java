package app.ninjin.springboottemplate.application.application.event;

/**
 * 代理承認イベント。代理承認が行われた時に発行される。
 *
 * @param applicationId 申請 ID
 * @param applicationTitle 申請タイトル
 * @param proxyUserName 代理承認者名
 * @param recipientUserId 通知先ユーザー ID（元の承認者）
 */
public record ProxyApprovedEvent(
    Long applicationId, String applicationTitle, String proxyUserName, Long recipientUserId) {}
