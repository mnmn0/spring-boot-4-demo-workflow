package app.ninjin.springboottemplate.application.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** 差し戻し操作のフォームコマンド。 */
record SendBackCommand(@NotNull Integer sendBackToStepOrder, @NotBlank String comment) {}
