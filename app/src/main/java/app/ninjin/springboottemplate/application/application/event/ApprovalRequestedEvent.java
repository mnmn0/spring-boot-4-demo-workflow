package app.ninjin.springboottemplate.application.application.event;

import java.util.Set;

/**
 * 承認依頼イベント。申請提出時・承認後の次ステップ移行時・再申請時に発行される。
 *
 * @param applicationId 申請 ID
 * @param applicationTitle 申請タイトル
 * @param applicantName 申請者名
 * @param recipientUserIds 通知先ユーザー ID の集合
 */
public record ApprovalRequestedEvent(
    Long applicationId, String applicationTitle, String applicantName, Set<Long> recipientUserIds) {

  public ApprovalRequestedEvent {
    recipientUserIds = Set.copyOf(recipientUserIds);
  }
}
