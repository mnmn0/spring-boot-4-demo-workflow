package app.ninjin.springboottemplate.master.adapter.in.web.command;

import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.ApprovalTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.StepTypeDto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/** ルートテンプレートステップ作成リクエストのコマンドオブジェクト。 */
public record CreateRouteTemplateStepCommand(
    @NotNull StepTypeDto stepType,
    @NotNull ApprovalTypeDto approvalType,
    @Nullable Long assigneeUserId,
    @Nullable Long assigneePositionId,
    @Nullable @Size(max = 5000) String conditionJson) {}
