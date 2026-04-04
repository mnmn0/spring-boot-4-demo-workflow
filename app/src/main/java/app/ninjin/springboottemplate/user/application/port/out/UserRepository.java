package app.ninjin.springboottemplate.user.application.port.out;

import app.ninjin.springboottemplate.user.application.port.in.UserListItem;
import app.ninjin.springboottemplate.user.domain.User;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** ユーザーの永続化を担うリポジトリポート。 */
public interface UserRepository {

  /** 全ユーザーを部署名・役職名付きで取得する。 */
  List<UserListItem> findAllWithOrganization();

  /** IDでユーザーを検索する。 */
  Optional<User> findById(Long id);

  /** 新規ユーザーを登録し、生成されたIDを返す。 */
  Long insert(
      String name,
      String email,
      String passwordHash,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role);

  /** ユーザー情報を更新する。 */
  void update(
      Long id,
      String name,
      String email,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role);

  /** パスワードを更新する。 */
  void updatePassword(Long id, String passwordHash);

  /** ユーザーの有効/無効状態を更新する。 */
  void updateEnabled(Long id, boolean enabled);

  /** 指定メールアドレスのユーザーが存在するか確認する。 */
  boolean existsByEmail(String email);

  /** 指定IDを除外して、同じメールアドレスのユーザーが存在するか確認する。 */
  boolean existsByEmailExcludingId(String email, Long id);
}
