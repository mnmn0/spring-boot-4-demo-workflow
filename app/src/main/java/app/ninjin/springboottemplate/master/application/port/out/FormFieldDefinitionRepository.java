package app.ninjin.springboottemplate.master.application.port.out;

import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** フォームフィールド定義の永続化を担うリポジトリポート。 */
public interface FormFieldDefinitionRepository {

  /**
   * 指定された申請種別のフォームフィールド定義を取得する（論理削除済みを除く）。
   *
   * @param applicationTypeId 申請種別 ID
   * @return フォームフィールド定義のリスト（field_order 昇順）
   */
  List<FormFieldDefinition> findByApplicationTypeId(Long applicationTypeId);

  /**
   * 指定された ID のフォームフィールド定義を取得する（論理削除済みを除く）。
   *
   * @param id フォームフィールド定義 ID
   * @return フォームフィールド定義（存在しない場合は空）
   */
  Optional<FormFieldDefinition> findById(Long id);

  /**
   * 指定された申請種別内に同名のフィールドが存在するか確認する（論理削除済みを除く）。
   *
   * @param applicationTypeId 申請種別 ID
   * @param fieldName フィールド名
   * @return 存在する場合は true
   */
  boolean existsByApplicationTypeIdAndFieldName(Long applicationTypeId, String fieldName);

  /**
   * 指定された ID を除き、同じ申請種別内に同名のフィールドが存在するか確認する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param fieldName フィールド名
   * @param id 除外するフォームフィールド定義 ID
   * @return 存在する場合は true
   */
  boolean existsByApplicationTypeIdAndFieldNameExcludingId(
      Long applicationTypeId, String fieldName, Long id);

  /**
   * 新しいフォームフィールド定義を挿入し、生成された ID を返す。並び順は SQL 側で自動計算される。
   *
   * @param applicationTypeId 申請種別 ID
   * @param fieldName フィールド名
   * @param label 表示ラベル
   * @param fieldType フィールド種別
   * @param required 必須フラグ
   * @param optionsJson SELECT の選択肢 JSON 文字列（null 可）
   * @param usedForCondition 条件分岐に使用するフラグ
   * @return 生成されたフォームフィールド定義 ID
   */
  Long insert(
      Long applicationTypeId,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      @Nullable String optionsJson,
      boolean usedForCondition);

  /**
   * フォームフィールド定義を更新し、更新件数を返す。
   *
   * @param id フォームフィールド定義 ID
   * @param fieldName フィールド名
   * @param label 表示ラベル
   * @param fieldType フィールド種別
   * @param required 必須フラグ
   * @param optionsJson SELECT の選択肢 JSON 文字列（null 可）
   * @param usedForCondition 条件分岐に使用するフラグ
   * @return 更新件数
   */
  int update(
      Long id,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      @Nullable String optionsJson,
      boolean usedForCondition);

  /**
   * フォームフィールド定義を論理削除し、更新件数を返す。
   *
   * @param id フォームフィールド定義 ID
   * @return 更新件数
   */
  int softDelete(Long id);

  /**
   * フォームフィールドの並び順を更新し、更新件数を返す。
   *
   * @param id フォームフィールド定義 ID
   * @param applicationTypeId 申請種別 ID（所有権チェック用）
   * @param fieldOrder 新しい並び順
   * @return 更新件数
   */
  int updateOrder(Long id, Long applicationTypeId, int fieldOrder);
}
