package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;

import app.ninjin.springboottemplate.application.adapter.in.web.FormValueExtractor;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FormValueExtractorTest {

  @Test
  @DisplayName("field_プレフィックス付きパラメータからフォーム値を抽出すること")
  void extracts_field_prefixed_params() {
    Map<String, String> params = Map.of("field_1", "value1", "field_2", "value2", "other", "x");

    Map<Long, String> result = FormValueExtractor.extract(params);

    assertThat(result).containsOnly(Map.entry(1L, "value1"), Map.entry(2L, "value2"));
  }

  @Test
  @DisplayName("field_プレフィックスがない場合、空マップを返すこと")
  void returns_empty_when_no_field_params() {
    Map<String, String> params = Map.of("title", "test", "_csrf", "token");

    Map<Long, String> result = FormValueExtractor.extract(params);

    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("数値でないfield_キーは無視すること")
  void ignores_non_numeric_field_keys() {
    Map<String, String> params = Map.of("field_abc", "value", "field_1", "ok");

    Map<Long, String> result = FormValueExtractor.extract(params);

    assertThat(result).containsOnly(Map.entry(1L, "ok"));
  }
}
