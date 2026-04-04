package app.ninjin.springboottemplate.application.application.event;

import java.util.Set;

/**
 * 回覧確認イベント。回覧ステップが確認された時に発行される。
 *
 * @param applicationId 申請 ID
 * @param applicationTitle 申請タイトル
 * @param applicantName 申請者名
 * @param recipientUserIds 通知先ユーザー ID の集合（次ステップの担当者）
 */
public record ApplicationCirculatedEvent(
    Long applicationId, String applicationTitle, String applicantName, Set<Long> recipientUserIds) {

  public ApplicationCirculatedEvent {
    recipientUserIds = Set.copyOf(recipientUserIds);
  }
}
