package app.ninjin.springboottemplate.user;

/** 指定されたユーザーが存在しない場合にスローされる例外。 */
public class UserNotFoundException extends RuntimeException {

  public UserNotFoundException(Long id) {
    super("ユーザーが見つかりません: id=" + id);
  }
}
