package app.ninjin.springboottemplate.application.application.port.in;

import org.jspecify.annotations.Nullable;

/**
 * フォーム入力値の表示用レコード。フィールドラベルと入力値をペアで保持する。
 *
 * @param formFieldDefinitionId フォームフィールド定義 ID
 * @param fieldName フィールド名
 * @param label 表示ラベル
 * @param value 入力値
 */
public record FormValueDisplay(
    Long formFieldDefinitionId, String fieldName, String label, @Nullable String value) {}
