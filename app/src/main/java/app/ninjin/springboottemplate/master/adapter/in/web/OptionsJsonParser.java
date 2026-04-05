package app.ninjin.springboottemplate.master.adapter.in.web;

import app.ninjin.springboottemplate.master.application.port.in.dto.FieldOptionDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** フォームフィールドオプションの JSON をパースするコンポーネント。 */
@Component
@RequiredArgsConstructor
class OptionsJsonParser {

  private final JsonMapper jsonMapper;

  /**
   * オプション JSON 文字列を {@link FieldOptionDto} リストにパースする。
   *
   * @param optionsJson JSON 文字列（null または空文字列の場合は空リスト）
   * @return パースされた選択肢リスト
   */
  List<FieldOptionDto> parse(@Nullable String optionsJson) {
    if (optionsJson == null || optionsJson.isBlank()) {
      return List.of();
    }
    return jsonMapper.readValue(
        optionsJson,
        jsonMapper.getTypeFactory().constructCollectionType(List.class, FieldOptionDto.class));
  }
}
