package app.ninjin.springboottemplate.application.application.port.in.dto.approvals;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * 承認操作履歴の表示用 DTO。
 *
 * @param stepOrder ステップ順序
 * @param actorName 操作者名
 * @param actionType 操作種別
 * @param comment コメント
 * @param actedAt 操作日時
 */
public record ApprovalActionDisplayDto(
    int stepOrder,
    String actorName,
    ApprovalActionTypeDto actionType,
    @Nullable String comment,
    OffsetDateTime actedAt) {}
