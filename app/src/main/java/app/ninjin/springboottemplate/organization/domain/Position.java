package app.ninjin.springboottemplate.organization.domain;

import java.time.OffsetDateTime;

public record Position(
    Long id, String name, int level, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
