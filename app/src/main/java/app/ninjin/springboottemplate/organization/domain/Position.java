package app.ninjin.springboottemplate.organization.domain;

import java.time.OffsetDateTime;

/** 役職ドメインレコード。 */
public record Position(
    Long id, String name, int level, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
