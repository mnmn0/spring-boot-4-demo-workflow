package app.ninjin.springboottemplate.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/** ユーザー作成リクエストのコマンドオブジェクト。 */
record CreateUserCommand(
    @NotBlank @Size(max = 255) String name,
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(min = 8, max = 100) String password,
    @Nullable Long departmentId,
    @Nullable Long positionId,
    @NotBlank @Pattern(regexp = "ADMIN|USER") String role) {}
