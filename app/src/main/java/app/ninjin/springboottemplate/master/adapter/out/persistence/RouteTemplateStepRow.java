package app.ninjin.springboottemplate.master.adapter.out.persistence;

import java.time.OffsetDateTime;
import org.jspecify.annotations.NullUnmarked;
import org.jspecify.annotations.Nullable;

/** MyBatis マッパーからルートテンプレートステップの結果を受け取るための行オブジェクト。 */
@NullUnmarked
record RouteTemplateStepRow(
    Long id,
    Long routeTemplateId,
    int stepOrder,
    String stepType,
    String approvalType,
    @Nullable Long assigneeUserId,
    @Nullable Long assigneePositionId,
    @Nullable String condition,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
