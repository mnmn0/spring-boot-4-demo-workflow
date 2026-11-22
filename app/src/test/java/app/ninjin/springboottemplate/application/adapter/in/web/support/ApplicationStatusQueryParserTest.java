package app.ninjin.springboottemplate.application.adapter.in.web.support;

import static org.assertj.core.api.Assertions.assertThat;

import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationStatusDto;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ApplicationStatusQueryParserTest {

  @Test
  @DisplayName("statusがnullの場合、DRAFT/IN_PROGRESSを返すこと")
  void returns_default_when_null() {
    assertThat(ApplicationStatusQueryParser.parse(null))
        .containsExactlyInAnyOrder(ApplicationStatusDto.DRAFT, ApplicationStatusDto.IN_PROGRESS);
  }

  @Test
  @DisplayName("statusが空文字の場合、DRAFT/IN_PROGRESSを返すこと")
  void returns_default_when_blank() {
    assertThat(ApplicationStatusQueryParser.parse(""))
        .containsExactlyInAnyOrder(ApplicationStatusDto.DRAFT, ApplicationStatusDto.IN_PROGRESS);
  }

  @Test
  @DisplayName("有効なstatus値が指定された場合、その1件のみを返すこと")
  void returns_single_status_when_valid() {
    assertThat(ApplicationStatusQueryParser.parse("APPROVED"))
        .isEqualTo(Set.of(ApplicationStatusDto.APPROVED));
  }

  @Test
  @DisplayName("無効なstatus値が指定された場合、デフォルトにフォールバックすること")
  void returns_default_when_invalid() {
    assertThat(ApplicationStatusQueryParser.parse("INVALID_VALUE"))
        .containsExactlyInAnyOrder(ApplicationStatusDto.DRAFT, ApplicationStatusDto.IN_PROGRESS);
  }
}
