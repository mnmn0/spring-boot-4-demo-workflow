package app.ninjin.springboottemplate.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * マジックリンク認証の設定プロパティ。
 *
 * @param fromEmail メール送信元アドレス
 * @param baseUrl アプリケーションのベース URL
 */
@ConfigurationProperties("auth.magic-link")
record MagicLinkProperties(String fromEmail, String baseUrl) {}
