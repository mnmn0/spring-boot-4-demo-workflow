package app.ninjin.springboottemplate.application.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 下書き保存フォームのコマンドオブジェクト。 */
record SaveDraftCommand(@NotBlank @Size(max = 255) String title) {}
