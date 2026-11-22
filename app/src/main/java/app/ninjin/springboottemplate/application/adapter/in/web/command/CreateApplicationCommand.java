package app.ninjin.springboottemplate.application.adapter.in.web.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 申請作成フォームのコマンドオブジェクト。 */
public record CreateApplicationCommand(
    @NotNull Long applicationTypeId, @NotBlank @Size(max = 255) String title) {}
