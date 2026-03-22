package app.ninjin.springboottemplate.auth;

/** 認証用のユーザー情報。users テーブルからメールアドレス、パスワードハッシュ、ロール、有効フラグを保持する。 */
record AuthUser(Long id, String email, String passwordHash, String role, boolean enabled) {}
