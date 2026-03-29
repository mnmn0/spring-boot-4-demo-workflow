package app.ninjin.springboottemplate.master.domain;

import java.time.OffsetDateTime;

/** ルートテンプレートドメインレコード。申請種別ごとの承認ルート定義を表す。 */
public record RouteTemplate(
    Long id, Long applicationTypeId, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
