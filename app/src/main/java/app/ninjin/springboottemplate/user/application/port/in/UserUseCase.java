package app.ninjin.springboottemplate.user.application.port.in;

import app.ninjin.springboottemplate.user.domain.User;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** ユーザー管理に関するユースケースを定義するインターフェース。 */
public interface UserUseCase {

  /** 全ユーザーを組織情報付きで取得する。 */
  List<UserListItem> findAll();

  /** IDでユーザーを取得する。 */
  Optional<User> findById(Long id);

  /** 新規ユーザーを作成する。 */
  User create(
      String name,
      String email,
      String rawPassword,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role);

  /** ユーザー情報を更新する。 */
  User update(
      Long id,
      String name,
      String email,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role);

  /** パスワードをリセットする。 */
  void resetPassword(Long id, String rawPassword);

  /** ユーザーの有効/無効を切り替える。 */
  void toggleEnabled(Long id);
}
