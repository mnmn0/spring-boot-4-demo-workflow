package app.ninjin.springboottemplate.user.application.port.in.dto;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * ユーザー一覧表示用DTO。部署名・役職名をJOINで含む。
 *
 * @param id ユーザーID
 * @param name ユーザー名
 * @param email メールアドレス
 * @param departmentId 所属部署ID（未所属の場合 {@code null}）
 * @param departmentName 所属部署名（未所属の場合 {@code null}）
 * @param positionId 役職ID（未設定の場合 {@code null}）
 * @param positionName 役職名（未設定の場合 {@code null}）
 * @param role ロール（{@code ADMIN} または {@code USER}）
 * @param enabled アカウント有効フラグ
 * @param createdAt 作成日時
 */
public record UserListItem(
    Long id,
    String name,
    String email,
    @Nullable Long departmentId,
    @Nullable String departmentName,
    @Nullable Long positionId,
    @Nullable String positionName,
    String role,
    boolean enabled,
    OffsetDateTime createdAt) {}
