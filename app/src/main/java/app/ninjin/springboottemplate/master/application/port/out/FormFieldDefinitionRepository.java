package app.ninjin.springboottemplate.master.application.port.out;

import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** フォームフィールド定義の永続化を担うリポジトリポート。 */
public interface FormFieldDefinitionRepository {

  /** 指定された申請種別のフォームフィールド定義を取得する（論理削除済みを除く）。 */
  List<FormFieldDefinition> findByApplicationTypeId(Long applicationTypeId);

  /** 指定された ID のフォームフィールド定義を取得する（論理削除済みを除く）。 */
  Optional<FormFieldDefinition> findById(Long id);

  /** 指定された申請種別内に同名のフィールドが存在するか確認する（論理削除済みを除く）。 */
  boolean existsByApplicationTypeIdAndFieldName(Long applicationTypeId, String fieldName);

  /** 指定された ID を除き、同じ申請種別内に同名のフィールドが存在するか確認する。 */
  boolean existsByApplicationTypeIdAndFieldNameExcludingId(
      Long applicationTypeId, String fieldName, Long id);

  /** 新しいフォームフィールド定義を挿入し、生成された ID を返す。並び順は SQL 側で自動計算される。 */
  Long insert(
      Long applicationTypeId,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      @Nullable String optionsJson,
      boolean usedForCondition);

  /** フォームフィールド定義を更新し、更新件数を返す。 */
  int update(
      Long id,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      @Nullable String optionsJson,
      boolean usedForCondition);

  /** フォームフィールド定義を論理削除し、更新件数を返す。 */
  int softDelete(Long id);

  /** フォームフィールドの並び順を更新し、更新件数を返す。 */
  int updateOrder(Long id, Long applicationTypeId, int fieldOrder);
}
