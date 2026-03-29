package app.ninjin.springboottemplate.application.domain;

import java.time.OffsetDateTime;

/** 承認ステップドメインレコード。承認ルート内の個々のステップを表す。 */
public record ApprovalStep(
    Long id,
    Long approvalRouteId,
    int stepOrder,
    Long assigneeId,
    ApprovalStepType approvalType,
    ApprovalStepStatus status,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
