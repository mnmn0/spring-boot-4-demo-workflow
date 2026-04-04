package app.ninjin.springboottemplate.auth;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.Body;
import software.amazon.awssdk.services.ses.model.Content;
import software.amazon.awssdk.services.ses.model.Destination;
import software.amazon.awssdk.services.ses.model.Message;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;

/** AWS SES を使用してメールを送信するコンポーネント。 */
@Component
@RequiredArgsConstructor
class SesEmailSender {

  private static final Logger log = LoggerFactory.getLogger(SesEmailSender.class);

  private final SesClient sesClient;
  private final MagicLinkProperties properties;

  /**
   * マジックリンクメールを送信する。
   *
   * @param toEmail 送信先メールアドレス
   * @param subject メールの件名
   * @param magicLinkUrl ログイン用 URL
   */
  void sendMagicLink(String toEmail, String subject, String magicLinkUrl) {
    String bodyText =
        "以下のリンクをクリックしてログインしてください。\n\n"
            + magicLinkUrl
            + "\n\n"
            + "このリンクは15分間有効です。\n"
            + "このメールに心当たりがない場合は無視してください。";

    SendEmailRequest request =
        SendEmailRequest.builder()
            .source(properties.fromEmail())
            .destination(Destination.builder().toAddresses(toEmail).build())
            .message(
                Message.builder()
                    .subject(Content.builder().data(subject).charset("UTF-8").build())
                    .body(
                        Body.builder()
                            .text(Content.builder().data(bodyText).charset("UTF-8").build())
                            .build())
                    .build())
            .build();

    sesClient.sendEmail(request);
    log.info("Magic link email sent to {}", toEmail);
  }
}
