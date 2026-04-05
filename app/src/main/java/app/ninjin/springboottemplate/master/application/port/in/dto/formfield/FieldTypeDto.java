package app.ninjin.springboottemplate.master.application.port.in.dto.formfield;

/** フォームフィールドの種別を表す列挙型（公開 API 用）。ドメイン層の {@code FieldType} に対応する。 */
public enum FieldTypeDto {
  TEXT,
  TEXTAREA,
  NUMBER,
  DATE,
  SELECT,
  FILE
}
