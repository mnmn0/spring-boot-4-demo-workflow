package app.ninjin.springboottemplate.application.domain;

import java.time.OffsetDateTime;

/** 承認ルートドメインレコード。申請に紐づく承認ルートを表す。 */
public record ApprovalRoute(Long id, Long applicationId, OffsetDateTime createdAt) {}
