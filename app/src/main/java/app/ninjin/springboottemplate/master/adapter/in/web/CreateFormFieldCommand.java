package app.ninjin.springboottemplate.master.adapter.in.web;

import app.ninjin.springboottemplate.master.domain.FieldType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/** フォームフィールド作成リクエストのコマンドオブジェクト。 */
record CreateFormFieldCommand(
    @NotBlank @Size(max = 255) String fieldName,
    @NotBlank @Size(max = 255) String label,
    @NotNull FieldType fieldType,
    boolean required,
    @Nullable @Size(max = 5000) String optionsJson,
    boolean usedForCondition) {}
