package app.ninjin.springboottemplate.master.domain;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/** 申請種別ドメインレコード。経費精算・稟議・購入申請など、申請の種類を表す。 */
public record ApplicationType(
    Long id,
    String name,
    @Nullable String description,
    boolean enabled,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
