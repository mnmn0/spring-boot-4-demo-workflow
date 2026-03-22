package app.ninjin.springboottemplate.user;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/** ユーザードメインレコード。認証情報と組織上の所属を保持する。 */
public record User(
    Long id,
    String name,
    String email,
    String passwordHash,
    @Nullable Long departmentId,
    @Nullable Long positionId,
    String role,
    boolean enabled,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
