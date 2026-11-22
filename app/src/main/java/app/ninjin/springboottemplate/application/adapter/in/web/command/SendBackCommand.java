package app.ninjin.springboottemplate.application.adapter.in.web.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** 差し戻し操作のフォームコマンド。 */
public record SendBackCommand(@NotNull Integer sendBackToStepOrder, @NotBlank String comment) {}
