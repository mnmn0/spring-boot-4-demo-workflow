package app.ninjin.springboottemplate.organization.application.port.in.dto;

import java.time.OffsetDateTime;

/**
 * 役職の公開 API 用 DTO。ドメインオブジェクトをモジュール境界に漏洩させないために使用する。
 *
 * @param id 役職 ID
 * @param name 役職名
 * @param level 役職レベル
 * @param createdAt 作成日時
 */
public record PositionDto(Long id, String name, int level, OffsetDateTime createdAt) {}
