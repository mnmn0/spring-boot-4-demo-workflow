package app.ninjin.springboottemplate.auth;

/** マジックリンクメールの送信インターフェース。プロファイルに応じて実装を切り替える。 */
interface EmailSender {

  /**
   * マジックリンクメールを送信する。
   *
   * @param toEmail 送信先メールアドレス
   * @param subject メールの件名
   * @param magicLinkUrl ログイン用 URL
   */
  void sendMagicLink(String toEmail, String subject, String magicLinkUrl);
}
