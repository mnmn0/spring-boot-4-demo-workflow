package app.ninjin.springboottemplate.organization.adapter.in.web.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 役職更新リクエストのコマンドオブジェクト。 */
public record UpdatePositionCommand(@NotBlank @Size(max = 255) String name, @Min(1) int level) {}
