package app.ninjin.springboottemplate.application.domain;

import java.time.OffsetDateTime;

/** 申請ドメインレコード。ユーザーが作成した申請を表す。 */
public record Application(
    Long id,
    Long applicationTypeId,
    Long applicantId,
    String title,
    ApplicationStatus status,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {

  /**
   * 指定ユーザーがこの申請の所有者（申請者）であることを表明する。
   *
   * @param actorId 操作者のユーザー ID
   * @throws NotApplicationOwnerException 申請者でない場合
   */
  public void assertOwnedBy(Long actorId) {
    if (!applicantId.equals(actorId)) {
      throw new NotApplicationOwnerException(id, actorId);
    }
  }
}
