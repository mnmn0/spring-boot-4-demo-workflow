package app.ninjin.springboottemplate.application.adapter.in.web.command;

import jakarta.validation.constraints.NotBlank;

/** 却下操作のフォームコマンド。 */
public record RejectCommand(@NotBlank String comment) {}
