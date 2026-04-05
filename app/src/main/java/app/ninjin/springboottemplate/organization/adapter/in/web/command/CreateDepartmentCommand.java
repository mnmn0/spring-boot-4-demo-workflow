package app.ninjin.springboottemplate.organization.adapter.in.web.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/** 部署作成リクエストのコマンドオブジェクト。 */
public record CreateDepartmentCommand(
    @NotBlank @Size(max = 255) String name, @Nullable Long parentDepartmentId) {}
