package app.ninjin.springboottemplate.application.application.port.out;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** フォームフィールド定義参照のための出力ポート。application モジュールが form_field_definitions テーブルを疎結合で参照するために使用する。 */
public interface FormFieldReferenceRepository {

  /**
   * 指定された申請種別のフォームフィールド定義を取得する（論理削除済みを除く）。
   *
   * @param applicationTypeId 申請種別 ID
   * @return フォームフィールド定義参照のリスト（field_order 昇順）
   */
  List<FormFieldReference> findByApplicationTypeId(Long applicationTypeId);

  /**
   * フォームフィールド定義参照レコード。
   *
   * @param id フォームフィールド定義 ID
   * @param fieldName フィールド名
   * @param label 表示ラベル
   * @param fieldType フィールド種別（TEXT, NUMBER, SELECT 等）
   * @param required 必須フラグ
   * @param options SELECT の場合の選択肢 JSON（それ以外は null）
   * @param usedForCondition 条件分岐に使用するフラグ
   */
  record FormFieldReference(
      Long id,
      String fieldName,
      String label,
      String fieldType,
      boolean required,
      @Nullable String options,
      boolean usedForCondition) {}
}
