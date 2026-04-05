package app.ninjin.springboottemplate.master;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import app.ninjin.springboottemplate.master.application.FormFieldDefinitionApplicationService;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FieldOptionDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FieldTypeDto;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.application.port.out.FormFieldDefinitionRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import app.ninjin.springboottemplate.master.domain.FieldOption;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException;
import app.ninjin.springboottemplate.master.domain.FormFieldNameAlreadyExistsException;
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
class FormFieldDefinitionApplicationServiceTest {

  @Mock FormFieldDefinitionRepository formFieldDefinitionRepository;

  @Mock ApplicationTypeRepository applicationTypeRepository;

  @Spy JsonMapper jsonMapper = JsonMapper.builder().build();

  @InjectMocks FormFieldDefinitionApplicationService service;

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

    var result = service.findByApplicationTypeId(5L);

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().fieldName()).isEqualTo("amount");
    assertThat(result.getFirst().fieldType()).isEqualTo(FieldTypeDto.NUMBER);
  }

  @Test
  @DisplayName("IDでフォームフィールドを取得できること")
  void findById_returns_field() {
    var f = field(1L, 5L, "amount", FieldType.NUMBER);
    given(formFieldDefinitionRepository.findById(1L)).willReturn(Optional.of(f));

    var result = service.findById(1L);

    assertThat(result.fieldName()).isEqualTo("amount");
    assertThat(result.fieldType()).isEqualTo(FieldTypeDto.NUMBER);
  }

  @Test
  @DisplayName("存在しないIDの場合、例外が発生すること")
  void findById_throws_when_not_found() {
    given(formFieldDefinitionRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> service.findById(99L))
        .isInstanceOf(FormFieldDefinitionNotFoundException.class);
  }

  @Test
  @DisplayName("フォームフィールドを作成できること")
  void create_inserts_and_returns() {
    given(applicationTypeRepository.findById(5L))
        .willReturn(Optional.of(new ApplicationType(5L, "経費精算", null, true, NOW, NOW)));
    given(formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldName(5L, "amount"))
        .willReturn(false);
    given(
            formFieldDefinitionRepository.insert(
                eq(5L), eq("amount"), eq("金額"), eq(FieldType.NUMBER), eq(true), any(), eq(false)))
        .willReturn(1L);
    var expected = field(1L, 5L, "amount", FieldType.NUMBER);
    given(formFieldDefinitionRepository.findById(1L)).willReturn(Optional.of(expected));

    var result = service.create(5L, "amount", "金額", FieldTypeDto.NUMBER, true, List.of(), false);

    assertThat(result.fieldName()).isEqualTo("amount");
  }

  @Test
  @DisplayName("存在しない申請種別にフィールドを追加しようとすると例外が発生すること")
  void create_throws_when_application_type_not_found() {
    given(applicationTypeRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(
            () -> service.create(99L, "amount", "金額", FieldTypeDto.NUMBER, true, List.of(), false))
        .isInstanceOf(ApplicationTypeNotFoundException.class);
  }

  @Test
  @DisplayName("同名のフィールドが存在する場合、作成時に例外が発生すること")
  void create_throws_when_name_exists() {
    given(applicationTypeRepository.findById(5L))
        .willReturn(Optional.of(new ApplicationType(5L, "経費精算", null, true, NOW, NOW)));
    given(formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldName(5L, "amount"))
        .willReturn(true);

    assertThatThrownBy(
            () -> service.create(5L, "amount", "金額", FieldTypeDto.NUMBER, true, List.of(), false))
        .isInstanceOf(FormFieldNameAlreadyExistsException.class);
  }

  @Test
  @DisplayName("フォームフィールドを更新できること")
  void update_changes_and_returns() {
    var existing = field(1L, 5L, "amount", FieldType.NUMBER);
    given(formFieldDefinitionRepository.findById(1L)).willReturn(Optional.of(existing));
    given(
            formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldNameExcludingId(
                5L, "new_name", 1L))
        .willReturn(false);
    given(
            formFieldDefinitionRepository.update(
                eq(1L),
                eq("new_name"),
                eq("新ラベル"),
                eq(FieldType.TEXT),
                eq(false),
                any(),
                eq(false)))
        .willReturn(1);
    var updated =
        new FormFieldDefinition(
            1L,
            5L,
            0,
            "new_name",
            "新ラベル",
            FieldType.TEXT,
            false,
            List.of(),
            false,
            false,
            NOW,
            NOW);
    given(formFieldDefinitionRepository.findById(1L))
        .willReturn(Optional.of(existing))
        .willReturn(Optional.of(updated));

    var result = service.update(1L, "new_name", "新ラベル", FieldTypeDto.TEXT, false, List.of(), false);

    assertThat(result.fieldName()).isEqualTo("new_name");
  }

  @Test
  @DisplayName("更新時に同名の別フィールドが存在する場合、例外が発生すること")
  void update_throws_when_name_exists() {
    var existing = field(1L, 5L, "amount", FieldType.NUMBER);
    given(formFieldDefinitionRepository.findById(1L)).willReturn(Optional.of(existing));
    given(
            formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldNameExcludingId(
                5L, "existing_name", 1L))
        .willReturn(true);

    assertThatThrownBy(
            () ->
                service.update(
                    1L, "existing_name", "ラベル", FieldTypeDto.TEXT, false, List.of(), false))
        .isInstanceOf(FormFieldNameAlreadyExistsException.class);
  }

  @Test
  @DisplayName("存在しないフィールドを更新しようとすると例外が発生すること")
  void update_throws_when_not_found() {
    given(formFieldDefinitionRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(
            () -> service.update(99L, "name", "ラベル", FieldTypeDto.TEXT, false, List.of(), false))
        .isInstanceOf(FormFieldDefinitionNotFoundException.class);
  }

  @Test
  @DisplayName("フォームフィールドを論理削除できること")
  void delete_soft_deletes() {
    given(formFieldDefinitionRepository.softDelete(1L)).willReturn(1);

    service.delete(1L);

    then(formFieldDefinitionRepository).should().softDelete(1L);
  }

  @Test
  @DisplayName("存在しないフィールドを削除しようとすると例外が発生すること")
  void delete_throws_when_not_found() {
    given(formFieldDefinitionRepository.softDelete(99L)).willReturn(0);

    assertThatThrownBy(() -> service.delete(99L))
        .isInstanceOf(FormFieldDefinitionNotFoundException.class);
  }

  @Test
  @DisplayName("フォームフィールドの並び順を更新できること")
  void reorder_updates_order() {
    service.reorder(5L, List.of(3L, 1L, 2L));

    then(formFieldDefinitionRepository).should().updateOrder(3L, 5L, 0);
    then(formFieldDefinitionRepository).should().updateOrder(1L, 5L, 1);
    then(formFieldDefinitionRepository).should().updateOrder(2L, 5L, 2);
  }

  @Test
  @DisplayName("SELECTタイプでオプションを含むフィールドを作成できること")
  void create_with_options() {
    var options = List.of(new FieldOptionDto("opt1", "選択肢1"), new FieldOptionDto("opt2", "選択肢2"));
    given(applicationTypeRepository.findById(5L))
        .willReturn(Optional.of(new ApplicationType(5L, "経費精算", null, true, NOW, NOW)));
    given(formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldName(5L, "category"))
        .willReturn(false);
    given(
            formFieldDefinitionRepository.insert(
                eq(5L),
                eq("category"),
                eq("カテゴリ"),
                eq(FieldType.SELECT),
                eq(false),
                any(),
                eq(false)))
        .willReturn(1L);
    var expected =
        new FormFieldDefinition(
            1L,
            5L,
            0,
            "category",
            "カテゴリ",
            FieldType.SELECT,
            false,
            List.of(new FieldOption("opt1", "選択肢1"), new FieldOption("opt2", "選択肢2")),
            false,
            false,
            NOW,
            NOW);
    given(formFieldDefinitionRepository.findById(1L)).willReturn(Optional.of(expected));

    var result = service.create(5L, "category", "カテゴリ", FieldTypeDto.SELECT, false, options, false);

    assertThat(result.options()).hasSize(2);
    assertThat(result.options().getFirst().value()).isEqualTo("opt1");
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

      assertThat(result.applicationType().id()).isEqualTo(5L);
      assertThat(result.applicationType().name()).isEqualTo("経費精算");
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

      assertThat(result.applicationType().id()).isEqualTo(5L);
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
