package app.ninjin.springboottemplate.master.adapter.out.persistence;

import java.time.OffsetDateTime;
import org.jspecify.annotations.NullUnmarked;
import org.jspecify.annotations.Nullable;

/** MyBatis マッパーからの結果を受け取るための行オブジェクト。 */
@NullUnmarked
record FormFieldDefinitionRow(
    Long id,
    Long applicationTypeId,
    int fieldOrder,
    String fieldName,
    String label,
    String fieldType,
    boolean required,
    @Nullable String options,
    boolean usedForCondition,
    boolean deleted,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
