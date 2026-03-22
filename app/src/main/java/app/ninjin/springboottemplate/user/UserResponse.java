package app.ninjin.springboottemplate.user;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/** ユーザーAPIレスポンスDTO。passwordHashを含まない安全なレスポンス。 */
public record UserResponse(
    Long id,
    String name,
    String email,
    @Nullable Long departmentId,
    @Nullable Long positionId,
    String role,
    boolean enabled,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {

  /** User ドメインレコードからレスポンスDTOを生成する。 */
  static UserResponse from(User user) {
    return new UserResponse(
        user.id(),
        user.name(),
        user.email(),
        user.departmentId(),
        user.positionId(),
        user.role(),
        user.enabled(),
        user.createdAt(),
        user.updatedAt());
  }
}
