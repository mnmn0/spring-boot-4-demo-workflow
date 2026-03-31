package app.ninjin.springboottemplate.user.domain;

/** 指定されたユーザーが存在しない場合にスローされる例外。 */
public class UserNotFoundException extends RuntimeException {

  /**
   * @param id 見つからなかったユーザーのID
   */
  public UserNotFoundException(Long id) {
    super("ユーザーが見つかりません: id=" + id);
  }
}
