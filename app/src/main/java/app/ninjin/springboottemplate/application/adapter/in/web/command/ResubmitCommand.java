package app.ninjin.springboottemplate.application.adapter.in.web.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 再申請操作のフォームコマンド。 */
public record ResubmitCommand(@NotBlank @Size(max = 255) String title) {}
