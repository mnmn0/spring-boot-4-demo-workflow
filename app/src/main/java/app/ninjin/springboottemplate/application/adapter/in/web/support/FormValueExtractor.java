package app.ninjin.springboottemplate.application.adapter.in.web.support;

import java.util.HashMap;
import java.util.Map;

/** HTTP リクエストパラメータからフォーム入力値を抽出するユーティリティ。 */
public final class FormValueExtractor {

  private FormValueExtractor() {}

  /**
   * {@code field_*} プレフィックス付きパラメータからフォーム値を抽出する。
   *
   * @param allParams 全リクエストパラメータ
   * @return フォームフィールド定義 ID → 値のマップ
   */
  public static Map<Long, String> extract(Map<String, String> allParams) {
    Map<Long, String> formValues = new HashMap<>();
    for (Map.Entry<String, String> entry : allParams.entrySet()) {
      if (entry.getKey().startsWith("field_")) {
        try {
          Long fieldId = Long.parseLong(entry.getKey().substring(6));
          formValues.put(fieldId, entry.getValue());
        } catch (NumberFormatException e) {
          // ignore non-numeric field keys
        }
      }
    }
    return formValues;
  }
}
