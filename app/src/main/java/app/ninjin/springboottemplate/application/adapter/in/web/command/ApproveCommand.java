package app.ninjin.springboottemplate.application.adapter.in.web.command;

import org.jspecify.annotations.Nullable;

/** 承認操作のフォームコマンド。 */
public record ApproveCommand(@Nullable String comment) {}
