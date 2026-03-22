package app.ninjin.springboottemplate.organization.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 部署更新リクエストのコマンドオブジェクト。 */
record UpdateDepartmentCommand(@NotBlank @Size(max = 255) String name) {}
