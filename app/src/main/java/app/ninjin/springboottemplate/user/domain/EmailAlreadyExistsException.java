package app.ninjin.springboottemplate.user.domain;

/** 同じメールアドレスのユーザーが既に存在する場合にスローされる例外。 */
public class EmailAlreadyExistsException extends RuntimeException {

  /**
   * @param email 重複したメールアドレス
   */
  public EmailAlreadyExistsException(String email) {
    super("このメールアドレスは既に使用されています: " + email);
  }
}
