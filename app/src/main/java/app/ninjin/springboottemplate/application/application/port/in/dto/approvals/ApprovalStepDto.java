package app.ninjin.springboottemplate.application.application.port.in.dto.approvals;

import java.time.OffsetDateTime;

/**
 * 承認ステップの公開 API 用 DTO。
 *
 * @param id 承認ステップ ID
 * @param approvalRouteId 承認ルート ID
 * @param stepOrder ステップ順序
 * @param assigneeId 担当者のユーザー ID
 * @param approvalType 承認タイプ
 * @param status ステップステータス
 * @param createdAt 作成日時
 * @param updatedAt 更新日時
 */
public record ApprovalStepDto(
    Long id,
    Long approvalRouteId,
    int stepOrder,
    Long assigneeId,
    ApprovalStepTypeDto approvalType,
    ApprovalStepStatusDto status,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
