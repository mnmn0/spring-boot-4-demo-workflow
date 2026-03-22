package app.ninjin.springboottemplate.user;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** ユーザーテーブルへのMyBatisマッパー。 */
@Mapper
public interface UserMapper {

  /** 全ユーザーを部署名・役職名付きで取得する。 */
  List<UserListItem> findAllWithOrganization();

  /**
   * IDでユーザーを検索する。
   *
   * @param id ユーザーID
   * @return 該当ユーザー。見つからない場合は {@code null}
   */
  @Nullable User findById(Long id);

  /**
   * 新規ユーザーを登録する。
   *
   * @param name ユーザー名
   * @param email メールアドレス
   * @param passwordHash ハッシュ化済みパスワード
   * @param departmentId 所属部署ID
   * @param positionId 役職ID
   * @param role ロール
   * @return 採番されたユーザーID
   */
  Long insert(
      @Param("name") String name,
      @Param("email") String email,
      @Param("passwordHash") String passwordHash,
      @Param("departmentId") @Nullable Long departmentId,
      @Param("positionId") @Nullable Long positionId,
      @Param("role") String role);

  /**
   * ユーザー情報を更新する。
   *
   * @param id ユーザーID
   * @param name ユーザー名
   * @param email メールアドレス
   * @param departmentId 所属部署ID
   * @param positionId 役職ID
   * @param role ロール
   */
  void update(
      @Param("id") Long id,
      @Param("name") String name,
      @Param("email") String email,
      @Param("departmentId") @Nullable Long departmentId,
      @Param("positionId") @Nullable Long positionId,
      @Param("role") String role);

  /**
   * パスワードを更新する。
   *
   * @param id ユーザーID
   * @param passwordHash 新しいハッシュ化済みパスワード
   */
  void updatePassword(@Param("id") Long id, @Param("passwordHash") String passwordHash);

  /**
   * ユーザーの有効/無効状態を更新する。
   *
   * @param id ユーザーID
   * @param enabled 有効フラグ
   */
  void updateEnabled(@Param("id") Long id, @Param("enabled") boolean enabled);

  /**
   * 指定メールアドレスのユーザーが存在するか確認する。
   *
   * @param email メールアドレス
   * @return 存在する場合 {@code true}
   */
  boolean existsByEmail(String email);

  /**
   * 指定IDを除外して、同じメールアドレスのユーザーが存在するか確認する。
   *
   * @param email メールアドレス
   * @param id 除外するユーザーID
   * @return 存在する場合 {@code true}
   */
  boolean existsByEmailExcludingId(@Param("email") String email, @Param("id") Long id);
}
