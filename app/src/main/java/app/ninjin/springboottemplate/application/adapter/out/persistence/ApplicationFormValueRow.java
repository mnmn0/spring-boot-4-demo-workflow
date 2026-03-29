package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.time.OffsetDateTime;
import org.jspecify.annotations.NullUnmarked;

/** application_form_values テーブルの行マッピング用レコード。 */
@NullUnmarked
record ApplicationFormValueRow(
    Long id,
    Long applicationId,
    Long formFieldDefinitionId,
    String value,
    OffsetDateTime createdAt) {}
