package app.ninjin.springboottemplate.master.application.port.in;

import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.FieldOption;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import java.util.List;
import java.util.Map;

/** フォームフィールド定義に関するユースケースを定義するインターフェース。 */
public interface FormFieldDefinitionUseCase {

  /**
   * フォームフィールド定義管理画面の一覧表示に必要なデータを取得する。
   *
   * @param applicationTypeId 申請種別 ID
   * @return 一覧表示データ
   * @throws app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException
   *     申請種別が見つからない場合
   */
  FormFieldIndexData loadIndexData(Long applicationTypeId);

  /**
   * フォームフィールド定義管理画面の一覧表示データ。
   *
   * @param applicationType 申請種別
   * @param formFields フォームフィールド定義のリスト
   * @param optionsJsonMap フィールド ID → オプション JSON 文字列のマップ
   */
  record FormFieldIndexData(
      ApplicationType applicationType,
      List<FormFieldDefinition> formFields,
      Map<Long, String> optionsJsonMap) {}

  /**
   * 指定された申請種別のフォームフィールド定義を取得する（論理削除済みを除く）。
   *
   * @param applicationTypeId 申請種別 ID
   * @return フォームフィールド定義のリスト（field_order 昇順）
   */
  List<FormFieldDefinition> findByApplicationTypeId(Long applicationTypeId);

  /**
   * 指定された ID のフォームフィールド定義を取得する。
   *
   * @param id フォームフィールド定義 ID
   * @return フォームフィールド定義
   * @throws app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException
   *     フィールドが見つからない場合
   */
  FormFieldDefinition findById(Long id);

  /**
   * 新しいフォームフィールド定義を作成する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param fieldName フィールド名（申請種別内で一意）
   * @param label 表示ラベル
   * @param fieldType フィールド種別
   * @param required 必須フラグ
   * @param options SELECT の場合の選択肢リスト（それ以外は空リスト）
   * @param usedForCondition 条件分岐に使用するフラグ
   * @return 作成されたフォームフィールド定義
   * @throws app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException
   *     申請種別が見つからない場合
   * @throws app.ninjin.springboottemplate.master.domain.FormFieldNameAlreadyExistsException
   *     同名のフィールドが既に存在する場合
   */
  FormFieldDefinition create(
      Long applicationTypeId,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      List<FieldOption> options,
      boolean usedForCondition);

  /**
   * フォームフィールド定義を更新する。
   *
   * @param id フォームフィールド定義 ID
   * @param fieldName フィールド名（申請種別内で一意）
   * @param label 表示ラベル
   * @param fieldType フィールド種別
   * @param required 必須フラグ
   * @param options SELECT の場合の選択肢リスト（それ以外は空リスト）
   * @param usedForCondition 条件分岐に使用するフラグ
   * @return 更新されたフォームフィールド定義
   * @throws app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException
   *     フィールドが見つからない場合
   * @throws app.ninjin.springboottemplate.master.domain.FormFieldNameAlreadyExistsException
   *     同名のフィールドが既に存在する場合
   */
  FormFieldDefinition update(
      Long id,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      List<FieldOption> options,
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
