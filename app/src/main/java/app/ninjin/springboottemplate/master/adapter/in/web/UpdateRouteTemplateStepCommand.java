package app.ninjin.springboottemplate.master.adapter.in.web;

import app.ninjin.springboottemplate.master.application.port.in.dto.ApprovalTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.StepTypeDto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/** ルートテンプレートステップ更新リクエストのコマンドオブジェクト。 */
record UpdateRouteTemplateStepCommand(
    @NotNull StepTypeDto stepType,
    @NotNull ApprovalTypeDto approvalType,
    @Nullable Long assigneeUserId,
    @Nullable Long assigneePositionId,
    @Nullable @Size(max = 5000) String conditionJson) {}
