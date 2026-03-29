package app.ninjin.springboottemplate.master;

import static org.assertj.core.api.Assertions.assertThat;

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.application.port.out.FormFieldDefinitionRepository;
import app.ninjin.springboottemplate.master.domain.FieldType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class FormFieldDefinitionRepositoryTest {

  @Autowired FormFieldDefinitionRepository formFieldDefinitionRepository;

  @Autowired ApplicationTypeRepository applicationTypeRepository;

  private Long applicationTypeId;

  @BeforeEach
  void setUp() {
    applicationTypeId = applicationTypeRepository.insert("テスト申請種別", null);
  }

  @Test
  @DisplayName("フォームフィールドを登録して申請種別IDで取得できること")
  void insert_and_findByApplicationTypeId() {
    var id =
        formFieldDefinitionRepository.insert(
            applicationTypeId, "amount", "金額", FieldType.NUMBER, true, null, false);

    var fields = formFieldDefinitionRepository.findByApplicationTypeId(applicationTypeId);

    assertThat(fields).hasSize(1);
    assertThat(fields.getFirst().id()).isEqualTo(id);
    assertThat(fields.getFirst().fieldName()).isEqualTo("amount");
    assertThat(fields.getFirst().label()).isEqualTo("金額");
    assertThat(fields.getFirst().fieldType()).isEqualTo(FieldType.NUMBER);
    assertThat(fields.getFirst().required()).isTrue();
    assertThat(fields.getFirst().options()).isEmpty();
  }

  @Test
  @DisplayName("IDでフォームフィールドを取得できること")
  void findById_returns_field_when_found() {
    var id =
        formFieldDefinitionRepository.insert(
            applicationTypeId, "title", "タイトル", FieldType.TEXT, true, null, false);

    var result = formFieldDefinitionRepository.findById(id);

    assertThat(result).isPresent();
    assertThat(result.get().fieldName()).isEqualTo("title");
    assertThat(result.get().applicationTypeId()).isEqualTo(applicationTypeId);
  }

  @Test
  @DisplayName("存在しないIDを指定した場合、空のOptionalを返すこと")
  void findById_returns_empty_when_not_found() {
    assertThat(formFieldDefinitionRepository.findById(99999L)).isEmpty();
  }

  @Test
  @DisplayName("SELECTタイプでオプションをJSON保存・取得できること")
  void insert_and_find_with_options() {
    var optionsJson =
        "[{\"value\":\"opt1\",\"label\":\"選択肢1\"},{\"value\":\"opt2\",\"label\":\"選択肢2\"}]";
    var id =
        formFieldDefinitionRepository.insert(
            applicationTypeId, "category", "カテゴリ", FieldType.SELECT, false, optionsJson, false);

    var result = formFieldDefinitionRepository.findById(id);

    assertThat(result).isPresent();
    assertThat(result.get().fieldType()).isEqualTo(FieldType.SELECT);
    assertThat(result.get().options()).hasSize(2);
    assertThat(result.get().options().getFirst().value()).isEqualTo("opt1");
    assertThat(result.get().options().getFirst().label()).isEqualTo("選択肢1");
  }

  @Test
  @DisplayName("フォームフィールドを更新できること")
  void update_changes_field() {
    var id =
        formFieldDefinitionRepository.insert(
            applicationTypeId, "old_name", "旧ラベル", FieldType.TEXT, false, null, false);

    var affected =
        formFieldDefinitionRepository.update(
            id, "new_name", "新ラベル", FieldType.TEXTAREA, true, null, true);

    assertThat(affected).isEqualTo(1);
    var updated = formFieldDefinitionRepository.findById(id);
    assertThat(updated).isPresent();
    assertThat(updated.get().fieldName()).isEqualTo("new_name");
    assertThat(updated.get().label()).isEqualTo("新ラベル");
    assertThat(updated.get().fieldType()).isEqualTo(FieldType.TEXTAREA);
    assertThat(updated.get().required()).isTrue();
    assertThat(updated.get().usedForCondition()).isTrue();
  }

  @Test
  @DisplayName("論理削除するとfindByApplicationTypeIdから除外されること")
  void softDelete_excludes_from_list() {
    var id =
        formFieldDefinitionRepository.insert(
            applicationTypeId, "deleted_field", "削除対象", FieldType.TEXT, false, null, false);

    var affected = formFieldDefinitionRepository.softDelete(id);

    assertThat(affected).isEqualTo(1);
    var fields = formFieldDefinitionRepository.findByApplicationTypeId(applicationTypeId);
    assertThat(fields).noneMatch(f -> f.id().equals(id));
  }

  @Test
  @DisplayName("論理削除するとfindByIdから除外されること")
  void softDelete_excludes_from_findById() {
    var id =
        formFieldDefinitionRepository.insert(
            applicationTypeId, "deleted_field", "削除対象", FieldType.TEXT, false, null, false);

    formFieldDefinitionRepository.softDelete(id);

    assertThat(formFieldDefinitionRepository.findById(id)).isEmpty();
  }

  @Test
  @DisplayName("フィールドの並び順を更新できること")
  void updateOrder_changes_field_order() {
    var id1 =
        formFieldDefinitionRepository.insert(
            applicationTypeId, "field_a", "フィールドA", FieldType.TEXT, false, null, false);
    var id2 =
        formFieldDefinitionRepository.insert(
            applicationTypeId, "field_b", "フィールドB", FieldType.TEXT, false, null, false);

    formFieldDefinitionRepository.updateOrder(id1, applicationTypeId, 1);
    formFieldDefinitionRepository.updateOrder(id2, applicationTypeId, 0);

    var fields = formFieldDefinitionRepository.findByApplicationTypeId(applicationTypeId);
    assertThat(fields.get(0).id()).isEqualTo(id2);
    assertThat(fields.get(1).id()).isEqualTo(id1);
  }

  @Test
  @DisplayName("同じ申請種別内に同名のフィールドが存在するか確認できること")
  void existsByApplicationTypeIdAndFieldName() {
    formFieldDefinitionRepository.insert(
        applicationTypeId, "amount", "金額", FieldType.NUMBER, true, null, false);

    assertThat(
            formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldName(
                applicationTypeId, "amount"))
        .isTrue();
    assertThat(
            formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldName(
                applicationTypeId, "nonexistent"))
        .isFalse();
  }

  @Test
  @DisplayName("指定IDを除外して同名フィールドの存在確認ができること")
  void existsByApplicationTypeIdAndFieldNameExcludingId() {
    var id =
        formFieldDefinitionRepository.insert(
            applicationTypeId, "amount", "金額", FieldType.NUMBER, true, null, false);

    assertThat(
            formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldNameExcludingId(
                applicationTypeId, "amount", id))
        .isFalse();

    formFieldDefinitionRepository.insert(
        applicationTypeId, "date", "日付", FieldType.DATE, false, null, false);

    assertThat(
            formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldNameExcludingId(
                applicationTypeId, "date", id))
        .isTrue();
  }
}
