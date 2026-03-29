package app.ninjin.springboottemplate.master.domain;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/** ルートテンプレートステップドメインレコード。承認ルートの個々のステップを表す。 */
public record RouteTemplateStep(
    Long id,
    Long routeTemplateId,
    int stepOrder,
    StepType stepType,
    ApprovalType approvalType,
    @Nullable Long assigneeUserId,
    @Nullable Long assigneePositionId,
    @Nullable StepCondition condition,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
