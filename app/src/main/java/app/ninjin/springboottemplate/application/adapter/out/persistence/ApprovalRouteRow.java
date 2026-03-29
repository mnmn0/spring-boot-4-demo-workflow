package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.time.OffsetDateTime;
import org.jspecify.annotations.NullUnmarked;

/** approval_routes テーブルの行マッピング用レコード。 */
@NullUnmarked
record ApprovalRouteRow(Long id, Long applicationId, OffsetDateTime createdAt) {}
