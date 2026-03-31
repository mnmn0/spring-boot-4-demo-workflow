package app.ninjin.springboottemplate.user.domain;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * ユーザードメインレコード。認証情報と組織上の所属を保持する。
 *
 * @param id ユーザーID
 * @param name ユーザー名
 * @param email メールアドレス
 * @param passwordHash ハッシュ化済みパスワード
 * @param departmentId 所属部署ID（未所属の場合 {@code null}）
 * @param positionId 役職ID（未設定の場合 {@code null}）
 * @param role ロール（{@code ADMIN} または {@code USER}）
 * @param enabled アカウント有効フラグ
 * @param createdAt 作成日時
 * @param updatedAt 更新日時
 */
public record User(
    Long id,
    String name,
    String email,
    String passwordHash,
    @Nullable Long departmentId,
    @Nullable Long positionId,
    String role,
    boolean enabled,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
