package app.ninjin.springboottemplate.application.application.port.in.dto;

import org.jspecify.annotations.Nullable;

/**
 * 申請種別情報の公開 API 用 DTO。
 *
 * @param id 申請種別 ID
 * @param name 申請種別名
 * @param description 説明
 * @param enabled 有効フラグ
 */
public record ApplicationTypeInfoDto(
    Long id, String name, @Nullable String description, boolean enabled) {}
