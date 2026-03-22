package app.ninjin.springboottemplate.master.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/** 申請種別更新リクエストのコマンドオブジェクト。 */
record UpdateApplicationTypeCommand(
    @NotBlank @Size(max = 255) String name, @Nullable @Size(max = 1000) String description) {}
