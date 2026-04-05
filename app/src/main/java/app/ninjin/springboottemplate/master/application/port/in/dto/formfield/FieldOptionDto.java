package app.ninjin.springboottemplate.master.application.port.in.dto.formfield;

/**
 * SELECT フィールドの選択肢を表す公開 API 用 DTO。
 *
 * @param value 選択肢の値
 * @param label 選択肢の表示ラベル
 */
public record FieldOptionDto(String value, String label) {}
