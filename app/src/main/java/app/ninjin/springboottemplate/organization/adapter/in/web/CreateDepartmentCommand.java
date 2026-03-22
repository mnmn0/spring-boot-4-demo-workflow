package app.ninjin.springboottemplate.organization.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/** 部署作成リクエストのコマンドオブジェクト。 */
record CreateDepartmentCommand(
    @NotBlank @Size(max = 255) String name, @Nullable Long parentDepartmentId) {}
