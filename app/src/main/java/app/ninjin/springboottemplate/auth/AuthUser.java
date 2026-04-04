package app.ninjin.springboottemplate.auth;

/**
 * 認証用のユーザー情報。users テーブルからメールアドレス、パスワードハッシュ、ロール、有効フラグを保持する。
 *
 * @param id ユーザー ID（主キー）
 * @param email メールアドレス（ログイン ID として使用）
 * @param passwordHash BCrypt でハッシュ化されたパスワード
 * @param role ユーザーのロール（{@code ADMIN} / {@code USER}）
 * @param enabled アカウントが有効かどうか
 */
public record AuthUser(Long id, String email, String passwordHash, String role, boolean enabled) {}
