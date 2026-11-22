package app.ninjin.springboottemplate.application.application.port.in.dto.forms;

import app.ninjin.springboottemplate.application.application.port.in.dto.shared.ApplicationTypeReferenceDto;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * 新規申請フォーム表示用 DTO。
 *
 * @param applicationTypes 有効な申請種別リスト
 * @param formFields 選択された申請種別のフォームフィールド定義リスト
 * @param selectedTypeId 選択された申請種別 ID
 */
public record NewFormDataDto(
    List<ApplicationTypeReferenceDto> applicationTypes,
    List<FormFieldInfoDto> formFields,
    @Nullable Long selectedTypeId) {

  public NewFormDataDto {
    applicationTypes = List.copyOf(applicationTypes);
    formFields = List.copyOf(formFields);
  }
}
