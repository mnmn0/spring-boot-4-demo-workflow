package app.ninjin.springboottemplate.auth;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.services.ses.SesClient;

/** 認証関連の Bean 定義。SES クライアントとプロパティの有効化を行う。 */
@Configuration
@EnableConfigurationProperties(MagicLinkProperties.class)
class AuthConfig {

  /**
   * AWS SES クライアントを提供する。production プロファイルでのみ有効。リージョンと認証情報は AWS SDK のデフォルトプロバイダーチェーン（環境変数 {@code
   * AWS_REGION}、{@code AWS_ACCESS_KEY_ID}、{@code AWS_SECRET_ACCESS_KEY}）から取得する。
   */
  @Bean
  @Profile("production")
  SesClient sesClient() {
    return SesClient.create();
  }
}
