package app.ninjin.springboottemplate.application.application.port.in.dto.shared;

import org.jspecify.annotations.Nullable;

/**
 * {@code application} モジュールで使用する申請種別の参照用 DTO。
 *
 * <p>{@code master} モジュールの {@code ApplicationTypeDto} とは異なり、{@code application} モジュールが {@code
 * application_types} テーブルを Reference Repository で参照した結果を公開する DTO。master 側が持つ createdAt/updatedAt
 * は必要ないため保持しない。
 *
 * @param id 申請種別 ID
 * @param name 申請種別名
 * @param description 説明
 * @param enabled 有効フラグ
 */
public record ApplicationTypeReferenceDto(
    Long id, String name, @Nullable String description, boolean enabled) {}
