package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import org.jspecify.annotations.NullUnmarked;

/** proxy_approvals テーブルの行マッピング用レコード。 */
@NullUnmarked
record ProxyApprovalRow(
    Long id,
    Long originalUserId,
    Long proxyUserId,
    LocalDate startDate,
    LocalDate endDate,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
