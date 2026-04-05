package app.ninjin.springboottemplate.master.application.port.in.dto.formfield;

import app.ninjin.springboottemplate.master.application.port.in.dto.applicationtype.ApplicationTypeDto;
import java.util.List;
import java.util.Map;

/**
 * フォームフィールド定義管理画面の一覧表示データ（公開 API 用 DTO）。
 *
 * @param applicationType 申請種別
 * @param formFields フォームフィールド定義のリスト
 * @param optionsJsonMap フィールド ID → オプション JSON 文字列のマップ
 */
public record FormFieldIndexDataDto(
    ApplicationTypeDto applicationType,
    List<FormFieldDefinitionDto> formFields,
    Map<Long, String> optionsJsonMap) {

  public FormFieldIndexDataDto {
    formFields = List.copyOf(formFields);
    optionsJsonMap = Map.copyOf(optionsJsonMap);
  }
}
