package app.ninjin.springboottemplate.master.application;

import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FieldOptionDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/** フォームフィールドオプションの JSON をパースするコンポーネント。 */
@Component
@RequiredArgsConstructor
public class OptionsJsonParser {

  private final JsonMapper jsonMapper;

  /**
   * オプション JSON 文字列を {@link FieldOptionDto} リストにパースする。
   *
   * @param optionsJson JSON 文字列（null または空文字列の場合は空リスト）
   * @return パースされた選択肢リスト
   * @throws IllegalArgumentException JSON のパースに失敗した場合
   */
  public List<FieldOptionDto> parse(@Nullable String optionsJson) {
    if (optionsJson == null || optionsJson.isBlank()) {
      return List.of();
    }
    try {
      return jsonMapper.readValue(
          optionsJson,
          jsonMapper.getTypeFactory().constructCollectionType(List.class, FieldOptionDto.class));
    } catch (JacksonException e) {
      throw new IllegalArgumentException("Invalid options JSON: " + optionsJson, e);
    }
  }
}
