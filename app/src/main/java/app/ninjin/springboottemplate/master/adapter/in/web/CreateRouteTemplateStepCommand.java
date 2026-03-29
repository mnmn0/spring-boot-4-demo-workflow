package app.ninjin.springboottemplate.master.adapter.in.web;

import app.ninjin.springboottemplate.master.domain.ApprovalType;
import app.ninjin.springboottemplate.master.domain.StepType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/** ルートテンプレートステップ作成リクエストのコマンドオブジェクト。 */
record CreateRouteTemplateStepCommand(
    @NotNull StepType stepType,
    @NotNull ApprovalType approvalType,
    @Nullable Long assigneeUserId,
    @Nullable Long assigneePositionId,
    @Nullable @Size(max = 5000) String conditionJson) {}
