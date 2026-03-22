package app.ninjin.springboottemplate.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * パスワードリセットリクエストのコマンドオブジェクト。
 *
 * @param password 新しい平文パスワード（8〜100文字）
 */
record ResetPasswordCommand(@NotBlank @Size(min = 8, max = 100) String password) {}
