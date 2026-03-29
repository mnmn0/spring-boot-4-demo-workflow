package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.time.OffsetDateTime;
import org.jspecify.annotations.NullUnmarked;

/** approval_actions テーブルの行マッピング用レコード。 */
@NullUnmarked
record ApprovalActionRow(
    Long id,
    Long approvalStepId,
    Long actorUserId,
    Long proxyUserId,
    String actionType,
    String comment,
    Integer sendBackToStepOrder,
    OffsetDateTime actedAt) {}
