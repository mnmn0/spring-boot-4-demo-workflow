package app.ninjin.springboottemplate.master.application.port.in.dto.formfield;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * フォームフィールド定義の公開 API 用 DTO。ドメインオブジェクトをモジュール境界に漏洩させないために使用する。
 *
 * @param id フォームフィールド定義 ID
 * @param applicationTypeId 申請種別 ID
 * @param fieldOrder 表示順
 * @param fieldName フィールド名
 * @param label 表示ラベル
 * @param fieldType フィールド種別
 * @param required 必須フラグ
 * @param options 選択肢リスト
 * @param usedForCondition 条件分岐に使用するフラグ
 * @param deleted 論理削除フラグ
 * @param createdAt 作成日時
 * @param updatedAt 更新日時
 */
public record FormFieldDefinitionDto(
    Long id,
    Long applicationTypeId,
    int fieldOrder,
    String fieldName,
    String label,
    FieldTypeDto fieldType,
    boolean required,
    List<FieldOptionDto> options,
    boolean usedForCondition,
    boolean deleted,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {

  public FormFieldDefinitionDto {
    options = List.copyOf(options);
  }
}
