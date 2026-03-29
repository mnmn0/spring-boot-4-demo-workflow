package app.ninjin.springboottemplate.application.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

/** 却下操作のフォームコマンド。 */
record RejectCommand(@NotBlank String comment) {}
