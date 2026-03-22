package app.ninjin.springboottemplate.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** パスワードリセットリクエストのコマンドオブジェクト。 */
record ResetPasswordCommand(@NotBlank @Size(min = 8, max = 100) String password) {}
