package app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate;

import java.time.OffsetDateTime;

/**
 * ルートテンプレートの公開 API 用 DTO。ドメインオブジェクトをモジュール境界に漏洩させないために使用する。
 *
 * @param id ルートテンプレート ID
 * @param applicationTypeId 申請種別 ID
 * @param createdAt 作成日時
 * @param updatedAt 更新日時
 */
public record RouteTemplateDto(
    Long id, Long applicationTypeId, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
