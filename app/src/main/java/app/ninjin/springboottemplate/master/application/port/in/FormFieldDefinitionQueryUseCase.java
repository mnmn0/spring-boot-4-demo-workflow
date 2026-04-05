package app.ninjin.springboottemplate.master.application.port.in;

import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import java.util.List;
import java.util.Map;

/** フォームフィールド定義の参照系ユースケースを定義するインターフェース。 */
public interface FormFieldDefinitionQueryUseCase {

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
   * フォームフィールド定義管理画面の一覧表示データ。
   *
   * @param applicationType 申請種別
   * @param formFields フォームフィールド定義のリスト
   * @param optionsJsonMap フィールド ID → オプション JSON 文字列のマップ
   * @param fieldTypes 選択可能なフィールド種別
   */
  record FormFieldIndexData(
      ApplicationType applicationType,
      List<FormFieldDefinition> formFields,
      Map<Long, String> optionsJsonMap,
      List<FieldType> fieldTypes) {}
}
