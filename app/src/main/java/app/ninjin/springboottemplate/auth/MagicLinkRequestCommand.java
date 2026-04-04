package app.ninjin.springboottemplate.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * マジックリンクリクエストのコマンドオブジェクト。
 *
 * @param email ログインに使用するメールアドレス
 */
record MagicLinkRequestCommand(@NotBlank @Email @Size(max = 255) String email) {}
