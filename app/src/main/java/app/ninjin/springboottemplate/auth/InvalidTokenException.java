package app.ninjin.springboottemplate.auth;

/** マジックリンクトークンが無効（期限切れ・使用済み・不存在）の場合にスローされる例外。 */
class InvalidTokenException extends RuntimeException {

  InvalidTokenException(String message) {
    super(message);
  }
}
