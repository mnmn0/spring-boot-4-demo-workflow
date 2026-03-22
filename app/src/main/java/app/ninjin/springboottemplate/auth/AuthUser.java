package app.ninjin.springboottemplate.auth;

/** 認証用のユーザー情報。users テーブルからメールアドレスとパスワードハッシュのみ保持する。 */
record AuthUser(Long id, String email, String passwordHash) {}
