package app.ninjin.springboottemplate.application.domain;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * 承認操作の履歴を表すドメインレコード。
 *
 * @param id 承認操作 ID
 * @param approvalStepId 承認ステップ ID
 * @param actorUserId 操作者のユーザー ID
 * @param proxyUserId 代理元のユーザー ID（代理承認でない場合は null）
 * @param actionType 操作種別
 * @param comment コメント
 * @param sendBackToStepOrder 差し戻し先ステップ順序（SEND_BACK の場合のみ）
 * @param actedAt 操作日時
 */
public record ApprovalAction(
    Long id,
    Long approvalStepId,
    Long actorUserId,
    @Nullable Long proxyUserId,
    ApprovalActionType actionType,
    @Nullable String comment,
    @Nullable Integer sendBackToStepOrder,
    OffsetDateTime actedAt) {}
