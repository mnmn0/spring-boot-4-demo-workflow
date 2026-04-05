package app.ninjin.springboottemplate.master;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.master.application.FormFieldDefinitionQueryService;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.application.port.out.FormFieldDefinitionRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import app.ninjin.springboottemplate.master.domain.FieldOption;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class FormFieldDefinitionQueryServiceTest {

  @Mock FormFieldDefinitionRepository formFieldDefinitionRepository;
  @Mock ApplicationTypeRepository applicationTypeRepository;
  @Spy JsonMapper jsonMapper = JsonMapper.builder().build();

  @InjectMocks FormFieldDefinitionQueryService service;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private FormFieldDefinition field(Long id, Long appTypeId, String fieldName, FieldType type) {
    return new FormFieldDefinition(
        id, appTypeId, 0, fieldName, fieldName, type, false, List.of(), false, false, NOW, NOW);
  }

  @Test
  @DisplayName("申請種別IDでフォームフィールド一覧を取得できること")
  void findByApplicationTypeId_returns_fields() {
    var fields = List.of(field(1L, 5L, "amount", FieldType.NUMBER));
    given(formFieldDefinitionRepository.findByApplicationTypeId(5L)).willReturn(fields);

    assertThat(service.findByApplicationTypeId(5L)).isEqualTo(fields);
  }

  @Test
  @DisplayName("IDでフォームフィールドを取得できること")
  void findById_returns_field() {
    var f = field(1L, 5L, "amount", FieldType.NUMBER);
    given(formFieldDefinitionRepository.findById(1L)).willReturn(Optional.of(f));

    assertThat(service.findById(1L)).isEqualTo(f);
  }

  @Test
  @DisplayName("存在しないIDの場合、例外が発生すること")
  void findById_throws_when_not_found() {
    given(formFieldDefinitionRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> service.findById(99L))
        .isInstanceOf(FormFieldDefinitionNotFoundException.class);
  }

  @Nested
  @DisplayName("一覧表示データ取得")
  class LoadIndexData {

    @Test
    @DisplayName("フィールドとオプションJSONマップを含むデータを返すこと")
    void returns_data_with_options_json() {
      var appType = new ApplicationType(5L, "経費精算", null, true, NOW, NOW);
      given(applicationTypeRepository.findById(5L)).willReturn(Optional.of(appType));

      var options = List.of(new FieldOption("opt1", "選択肢1"), new FieldOption("opt2", "選択肢2"));
      var fieldWithOptions =
          new FormFieldDefinition(
              1L,
              5L,
              0,
              "category",
              "カテゴリ",
              FieldType.SELECT,
              false,
              options,
              false,
              false,
              NOW,
              NOW);
      var fieldWithoutOptions =
          new FormFieldDefinition(
              2L, 5L, 1, "amount", "金額", FieldType.NUMBER, true, List.of(), false, false, NOW, NOW);
      given(formFieldDefinitionRepository.findByApplicationTypeId(5L))
          .willReturn(List.of(fieldWithOptions, fieldWithoutOptions));

      var result = service.loadIndexData(5L);

      assertThat(result.applicationType()).isEqualTo(appType);
      assertThat(result.formFields()).hasSize(2);
      assertThat(result.optionsJsonMap()).containsKey(1L);
      assertThat(result.optionsJsonMap()).doesNotContainKey(2L);
    }

    @Test
    @DisplayName("フィールドがない場合、空のデータを返すこと")
    void returns_empty_when_no_fields() {
      var appType = new ApplicationType(5L, "経費精算", null, true, NOW, NOW);
      given(applicationTypeRepository.findById(5L)).willReturn(Optional.of(appType));
      given(formFieldDefinitionRepository.findByApplicationTypeId(5L)).willReturn(List.of());

      var result = service.loadIndexData(5L);

      assertThat(result.applicationType()).isEqualTo(appType);
      assertThat(result.formFields()).isEmpty();
      assertThat(result.optionsJsonMap()).isEmpty();
    }

    @Test
    @DisplayName("存在しない申請種別IDの場合、例外が発生すること")
    void throws_when_application_type_not_found() {
      given(applicationTypeRepository.findById(99L)).willReturn(Optional.empty());

      assertThatThrownBy(() -> service.loadIndexData(99L))
          .isInstanceOf(ApplicationTypeNotFoundException.class);
    }
  }
}
