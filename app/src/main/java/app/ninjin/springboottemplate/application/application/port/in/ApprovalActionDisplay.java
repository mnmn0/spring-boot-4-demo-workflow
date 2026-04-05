package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.domain.ApprovalActionType;
import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * 承認操作履歴の表示用レコード。
 *
 * @param stepOrder ステップ順序
 * @param actorName 操作者名
 * @param actionType 操作種別
 * @param comment コメント
 * @param actedAt 操作日時
 */
public record ApprovalActionDisplay(
    int stepOrder,
    String actorName,
    ApprovalActionType actionType,
    @Nullable String comment,
    OffsetDateTime actedAt) {}
