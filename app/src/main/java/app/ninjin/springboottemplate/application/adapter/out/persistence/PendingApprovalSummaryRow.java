package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.time.OffsetDateTime;
import org.jspecify.annotations.NullUnmarked;

/** 承認待ち一覧の行マッピング用レコード。 */
@NullUnmarked
record PendingApprovalSummaryRow(
    Long stepId,
    Long applicationId,
    String title,
    String applicationTypeName,
    String applicantName,
    int stepOrder,
    Long assigneeId,
    OffsetDateTime createdAt) {}
