package app.ninjin.springboottemplate.user.application.port.in.dto;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * ユーザーの公開 API 用 DTO。ドメインオブジェクトをモジュール境界に漏洩させないために使用する。
 *
 * @param id ユーザーID
 * @param name ユーザー名
 * @param email メールアドレス
 * @param departmentId 所属部署ID（未所属の場合 {@code null}）
 * @param positionId 役職ID（未設定の場合 {@code null}）
 * @param role ロール（{@code ADMIN} または {@code USER}）
 * @param enabled アカウント有効フラグ
 * @param createdAt 作成日時
 * @param updatedAt 更新日時
 */
public record UserDto(
    Long id,
    String name,
    String email,
    @Nullable Long departmentId,
    @Nullable Long positionId,
    String role,
    boolean enabled,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
