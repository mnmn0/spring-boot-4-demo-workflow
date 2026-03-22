package app.ninjin.springboottemplate.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/** ユーザー更新リクエストのコマンドオブジェクト。 */
record UpdateUserCommand(
    @NotBlank @Size(max = 255) String name,
    @NotBlank @Email @Size(max = 255) String email,
    @Nullable Long departmentId,
    @Nullable Long positionId,
    @NotBlank @Pattern(regexp = "ADMIN|USER") String role) {}
