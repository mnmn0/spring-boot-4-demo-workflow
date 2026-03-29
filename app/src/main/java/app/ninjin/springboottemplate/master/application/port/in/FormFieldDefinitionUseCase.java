package app.ninjin.springboottemplate.master.application.port.in;

import app.ninjin.springboottemplate.master.domain.FieldOption;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import java.util.List;

/** フォームフィールド定義に関するユースケースを定義するインターフェース。 */
public interface FormFieldDefinitionUseCase {

  /** 指定された申請種別のフォームフィールド定義を取得する（論理削除済みを除く）。 */
  List<FormFieldDefinition> findByApplicationTypeId(Long applicationTypeId);

  /** 指定された ID のフォームフィールド定義を取得する。 */
  FormFieldDefinition findById(Long id);

  /** 新しいフォームフィールド定義を作成する。 */
  FormFieldDefinition create(
      Long applicationTypeId,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      List<FieldOption> options,
      boolean usedForCondition);

  /** フォームフィールド定義を更新する。 */
  FormFieldDefinition update(
      Long id,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      List<FieldOption> options,
      boolean usedForCondition);

  /** フォームフィールド定義を論理削除する。 */
  void delete(Long id);

  /** フォームフィールドの並び順を更新する。 */
  void reorder(Long applicationTypeId, List<Long> orderedIds);
}
