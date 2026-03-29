package app.ninjin.springboottemplate.master.adapter.in.web;

import app.ninjin.springboottemplate.master.domain.FieldType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/** フォームフィールド更新リクエストのコマンドオブジェクト。 */
record UpdateFormFieldCommand(
    @NotBlank @Size(max = 255) String fieldName,
    @NotBlank @Size(max = 255) String label,
    @NotNull FieldType fieldType,
    @Nullable Boolean required,
    @Nullable @Size(max = 5000) String optionsJson,
    @Nullable Boolean usedForCondition) {

  boolean isRequired() {
    return Boolean.TRUE.equals(required);
  }

  boolean isUsedForCondition() {
    return Boolean.TRUE.equals(usedForCondition);
  }
}
