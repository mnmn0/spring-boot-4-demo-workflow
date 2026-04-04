package app.ninjin.springboottemplate.application.domain;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/** 申請フォーム入力値ドメインレコード。 */
public record ApplicationFormValue(
    Long id,
    Long applicationId,
    Long formFieldDefinitionId,
    @Nullable String value,
    OffsetDateTime createdAt) {}
