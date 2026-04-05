package app.ninjin.springboottemplate.master.application.port.in.dto.applicationtype;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * 申請種別の公開 API 用 DTO。ドメインオブジェクトをモジュール境界に漏洩させないために使用する。
 *
 * @param id 申請種別 ID
 * @param name 申請種別名
 * @param description 説明
 * @param enabled 有効フラグ
 * @param createdAt 作成日時
 * @param updatedAt 更新日時
 */
public record ApplicationTypeDto(
    Long id,
    String name,
    @Nullable String description,
    boolean enabled,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
