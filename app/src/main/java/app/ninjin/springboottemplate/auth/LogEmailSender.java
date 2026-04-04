package app.ninjin.springboottemplate.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 開発環境用のメール送信実装。実際にはメールを送信せず、ログに URL を出力する。 */
@Component
@Profile("!production")
class LogEmailSender implements EmailSender {

  private static final Logger log = LoggerFactory.getLogger(LogEmailSender.class);

  @Override
  public void sendMagicLink(String toEmail, String subject, String magicLinkUrl) {
    log.info("=== Magic Link (dev) === to: {}, url: {}", toEmail, magicLinkUrl);
  }
}
