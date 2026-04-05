package app.ninjin.springboottemplate.application.application.port.in.dto.forms;

import org.jspecify.annotations.Nullable;

/**
 * フォームフィールド定義情報の公開 API 用 DTO。
 *
 * @param id フォームフィールド定義 ID
 * @param fieldName フィールド名
 * @param label 表示ラベル
 * @param fieldType フィールド種別（TEXT, NUMBER, SELECT 等）
 * @param required 必須フラグ
 * @param options SELECT の場合の選択肢 JSON（それ以外は null）
 * @param usedForCondition 条件分岐に使用するフラグ
 */
public record FormFieldInfoDto(
    Long id,
    String fieldName,
    String label,
    String fieldType,
    boolean required,
    @Nullable String options,
    boolean usedForCondition) {}
