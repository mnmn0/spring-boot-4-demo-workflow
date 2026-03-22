package app.ninjin.springboottemplate.organization.adapter.in.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 役職作成リクエストのコマンドオブジェクト。 */
record CreatePositionCommand(@NotBlank @Size(max = 255) String name, @Min(1) int level) {}
