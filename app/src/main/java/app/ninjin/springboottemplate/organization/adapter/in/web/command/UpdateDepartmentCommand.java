package app.ninjin.springboottemplate.organization.adapter.in.web.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 部署更新リクエストのコマンドオブジェクト。 */
public record UpdateDepartmentCommand(@NotBlank @Size(max = 255) String name) {}
