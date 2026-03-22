package app.ninjin.springboottemplate.user;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/** ユーザー一覧表示用DTO。部署名・役職名をJOINで含む。 */
public record UserListItem(
    Long id,
    String name,
    String email,
    @Nullable Long departmentId,
    @Nullable String departmentName,
    @Nullable Long positionId,
    @Nullable String positionName,
    String role,
    boolean enabled,
    OffsetDateTime createdAt) {}
