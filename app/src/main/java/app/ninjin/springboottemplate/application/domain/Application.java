package app.ninjin.springboottemplate.application.domain;

import java.time.OffsetDateTime;

/** 申請ドメインレコード。ユーザーが作成した申請を表す。 */
public record Application(
    Long id,
    Long applicationTypeId,
    Long applicantId,
    String title,
    ApplicationStatus status,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
