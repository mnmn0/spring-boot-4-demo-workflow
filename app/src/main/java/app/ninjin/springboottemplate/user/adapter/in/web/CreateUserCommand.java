package app.ninjin.springboottemplate.user.adapter.in.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/**
 * ユーザー作成リクエストのコマンドオブジェクト。
 *
 * @param name ユーザー名
 * @param email メールアドレス
 * @param password 平文パスワード（8〜100文字）
 * @param departmentId 所属部署ID（任意）
 * @param positionId 役職ID（任意）
 * @param role ロール（{@code ADMIN} または {@code USER}）
 */
record CreateUserCommand(
    @NotBlank @Size(max = 255) String name,
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(min = 8, max = 100) String password,
    @Nullable Long departmentId,
    @Nullable Long positionId,
    @NotBlank @Pattern(regexp = "ADMIN|USER") String role) {}
