package app.ninjin.springboottemplate.master.domain;

import java.time.OffsetDateTime;
import java.util.List;

/** フォームフィールド定義ドメインレコード。申請種別ごとのフォーム項目を表す。 */
public record FormFieldDefinition(
    Long id,
    Long applicationTypeId,
    int fieldOrder,
    String fieldName,
    String label,
    FieldType fieldType,
    boolean required,
    List<FieldOption> options,
    boolean usedForCondition,
    boolean deleted,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {

  public FormFieldDefinition {
    options = List.copyOf(options);
  }
}
