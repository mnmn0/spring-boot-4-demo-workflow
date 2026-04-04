package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.time.OffsetDateTime;
import org.jspecify.annotations.NullUnmarked;

/** approval_steps テーブルの行マッピング用レコード。 */
@NullUnmarked
record ApprovalStepRow(
    Long id,
    Long approvalRouteId,
    int stepOrder,
    Long assigneeId,
    String approvalType,
    String status,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
