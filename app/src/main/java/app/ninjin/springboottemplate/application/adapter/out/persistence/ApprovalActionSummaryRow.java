package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.time.OffsetDateTime;
import org.jspecify.annotations.NullUnmarked;

/** 操作履歴サマリーの行マッピング用レコード。 */
@NullUnmarked
record ApprovalActionSummaryRow(
    int stepOrder, String actorName, String actionType, String comment, OffsetDateTime actedAt) {}
