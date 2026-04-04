package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.time.OffsetDateTime;
import org.jspecify.annotations.NullUnmarked;

/** applications テーブルの行マッピング用レコード。 */
@NullUnmarked
record ApplicationRow(
    Long id,
    Long applicationTypeId,
    Long applicantId,
    String title,
    String status,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
