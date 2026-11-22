package app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * ルートテンプレートステップの公開 API 用 DTO。ドメインオブジェクトをモジュール境界に漏洩させないために使用する。
 *
 * @param id ステップ ID
 * @param routeTemplateId ルートテンプレート ID
 * @param stepOrder ステップ順序
 * @param stepType ステップ種別
 * @param approvalType 承認タイプ
 * @param assigneeUserId 特定ユーザー ID
 * @param assigneePositionId 特定役職 ID
 * @param condition 条件分岐
 * @param createdAt 作成日時
 * @param updatedAt 更新日時
 */
public record RouteTemplateStepDto(
    Long id,
    Long routeTemplateId,
    int stepOrder,
    StepTypeDto stepType,
    ApprovalTypeDto approvalType,
    @Nullable Long assigneeUserId,
    @Nullable Long assigneePositionId,
    @Nullable StepConditionDto condition,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
