package app.ninjin.springboottemplate.application.application.port.in.dto;

import java.util.List;
import java.util.Map;

/**
 * 申請編集フォーム表示用 DTO。
 *
 * @param application 申請
 * @param applicationTypeName 申請種別名
 * @param formFields フォームフィールド定義リスト
 * @param formValueMap フォームフィールド定義 ID → 入力値のマップ
 */
public record EditFormDataDto(
    ApplicationDto application,
    String applicationTypeName,
    List<FormFieldInfoDto> formFields,
    Map<Long, String> formValueMap) {

  public EditFormDataDto {
    formFields = List.copyOf(formFields);
    formValueMap = Map.copyOf(formValueMap);
  }
}
