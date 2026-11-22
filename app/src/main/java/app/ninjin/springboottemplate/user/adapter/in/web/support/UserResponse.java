package app.ninjin.springboottemplate.user.adapter.in.web.support;

import app.ninjin.springboottemplate.user.application.port.in.dto.UserDto;
import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * ユーザーAPIレスポンスDTO。
 *
 * @param id ユーザーID
 * @param name ユーザー名
 * @param email メールアドレス
 * @param departmentId 所属部署ID（未所属の場合 {@code null}）
 * @param positionId 役職ID（未設定の場合 {@code null}）
 * @param role ロール（{@code ADMIN} または {@code USER}）
 * @param enabled アカウント有効フラグ
 * @param createdAt 作成日時
 * @param updatedAt 更新日時
 */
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

  /**
   * ユーザー DTO からレスポンスDTOを生成する。
   *
   * @param user 変換元のユーザー DTO
   * @return レスポンスDTO
   */
  public static UserResponse from(UserDto user) {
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
