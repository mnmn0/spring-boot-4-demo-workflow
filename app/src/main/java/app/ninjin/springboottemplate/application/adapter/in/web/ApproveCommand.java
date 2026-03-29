package app.ninjin.springboottemplate.application.adapter.in.web;

import org.jspecify.annotations.Nullable;

/** 承認操作のフォームコマンド。 */
record ApproveCommand(@Nullable String comment) {}
