package app.ninjin.springboottemplate.master.application.port.in;

import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** フォームフィールド定義の更新系ユースケースを定義するインターフェース。 */
public interface FormFieldDefinitionCommandUseCase {

  /**
   * 新しいフォームフィールド定義を作成する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param fieldName フィールド名（申請種別内で一意）
   * @param label 表示ラベル
   * @param fieldType フィールド種別
   * @param required 必須フラグ
   * @param optionsJson SELECT の場合の選択肢 JSON 文字列（それ以外は null）
   * @param usedForCondition 条件分岐に使用するフラグ
   * @return 作成されたフォームフィールド定義
   * @throws app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException
   *     申請種別が見つからない場合
   * @throws app.ninjin.springboottemplate.master.domain.FormFieldNameAlreadyExistsException
   *     同名のフィールドが既に存在する場合
   * @throws IllegalArgumentException optionsJson のパースに失敗した場合
   */
  FormFieldDefinition create(
      Long applicationTypeId,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      @Nullable String optionsJson,
      boolean usedForCondition);

  /**
   * フォームフィールド定義を更新する。
   *
   * @param id フォームフィールド定義 ID
   * @param fieldName フィールド名（申請種別内で一意）
   * @param label 表示ラベル
   * @param fieldType フィールド種別
   * @param required 必須フラグ
   * @param optionsJson SELECT の場合の選択肢 JSON 文字列（それ以外は null）
   * @param usedForCondition 条件分岐に使用するフラグ
   * @return 更新されたフォームフィールド定義
   * @throws app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException
   *     フィールドが見つからない場合
   * @throws app.ninjin.springboottemplate.master.domain.FormFieldNameAlreadyExistsException
   *     同名のフィールドが既に存在する場合
   * @throws IllegalArgumentException optionsJson のパースに失敗した場合
   */
  FormFieldDefinition update(
      Long id,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      @Nullable String optionsJson,
      boolean usedForCondition);

  /**
   * フォームフィールド定義を論理削除する。
   *
   * @param id フォームフィールド定義 ID
   * @throws app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException
   *     フィールドが見つからない場合
   */
  void delete(Long id);

  /**
   * フォームフィールドの並び順を更新する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param orderedIds 並び替え後のフィールド ID リスト（先頭が order=0）
   */
  void reorder(Long applicationTypeId, List<Long> orderedIds);
}
