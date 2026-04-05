package app.ninjin.springboottemplate.user.application.port.in;

import app.ninjin.springboottemplate.user.application.port.in.dto.UserDto;
import app.ninjin.springboottemplate.user.application.port.in.dto.UserListItem;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** ユーザー管理に関するユースケースを定義するインターフェース。 */
public interface UserUseCase {

  /** 全ユーザーを組織情報付きで取得する。 */
  List<UserListItem> findAll();

  /** IDでユーザーを取得する。 */
  Optional<UserDto> findById(Long id);

  /** 新規ユーザーを作成する。 */
  UserDto create(
      String name,
      String email,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role);

  /** ユーザー情報を更新する。 */
  UserDto update(
      Long id,
      String name,
      String email,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role);

  /** ユーザーの有効/無効を切り替える。 */
  void toggleEnabled(Long id);
}
