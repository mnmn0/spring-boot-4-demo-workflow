package app.ninjin.springboottemplate.user.adapter.out.persistence;

import app.ninjin.springboottemplate.user.application.port.in.UserListItem;
import app.ninjin.springboottemplate.user.domain.User;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** ユーザーテーブルへのMyBatisマッパー。 */
@Mapper
interface UserMapper {

  /** 全ユーザーを部署名・役職名付きで取得する。 */
  List<UserListItem> findAllWithOrganization();

  /** IDでユーザーを検索する。 */
  @Nullable User findById(Long id);

  /** 新規ユーザーを登録する。 */
  Long insert(
      @Param("name") String name,
      @Param("email") String email,
      @Param("passwordHash") String passwordHash,
      @Param("departmentId") @Nullable Long departmentId,
      @Param("positionId") @Nullable Long positionId,
      @Param("role") String role);

  /** ユーザー情報を更新する。 */
  void update(
      @Param("id") Long id,
      @Param("name") String name,
      @Param("email") String email,
      @Param("departmentId") @Nullable Long departmentId,
      @Param("positionId") @Nullable Long positionId,
      @Param("role") String role);

  /** パスワードを更新する。 */
  void updatePassword(@Param("id") Long id, @Param("passwordHash") String passwordHash);

  /** ユーザーの有効/無効状態を更新する。 */
  void updateEnabled(@Param("id") Long id, @Param("enabled") boolean enabled);

  /** 指定メールアドレスのユーザーが存在するか確認する。 */
  boolean existsByEmail(@Param("email") String email);

  /** 指定IDを除外して、同じメールアドレスのユーザーが存在するか確認する。 */
  boolean existsByEmailExcludingId(@Param("email") String email, @Param("id") Long id);
}
