package app.ninjin.springboottemplate.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * マジックリンク認証のコアロジック。トークンの発行・検証・メール送信を担う。
 *
 * <p>セキュリティ設計:
 *
 * <ul>
 *   <li>トークンは 32 バイトの {@link SecureRandom} で生成し、Base64URL エンコード
 *   <li>DB には SHA-256 ハッシュのみ保存（生トークンはメール URL にのみ含まれる）
 *   <li>トークン消費は {@code UPDATE ... WHERE used_at IS NULL AND expires_at > NOW()} でアトミックに実行
 *   <li>存在しないメールアドレスに対しても例外を投げない（メールアドレス列挙防止）
 * </ul>
 */
@Service
@RequiredArgsConstructor
class MagicLinkService {

  private static final Logger log = LoggerFactory.getLogger(MagicLinkService.class);
  private static final int TOKEN_BYTES = 32;
  private static final int TOKEN_EXPIRY_MINUTES = 15;
  private static final SecureRandom SECURE_RANDOM = new SecureRandom();

  private final MagicLinkTokenMapper magicLinkTokenMapper;
  private final AuthUserMapper authUserMapper;
  private final SesEmailSender sesEmailSender;
  private final MagicLinkProperties properties;
  private final MessageSource messageSource;

  /**
   * マジックリンクを発行してメール送信する。
   *
   * <p>メールアドレスが未登録またはアカウントが無効な場合は何もしない（列挙防止）。 同一メールアドレスの既存未使用トークンは事前に無効化する。
   *
   * @param email リクエストされたメールアドレス
   */
  @Transactional
  void requestMagicLink(String email) {
    AuthUser authUser = authUserMapper.findByEmail(email);
    if (authUser == null || !authUser.enabled()) {
      return;
    }

    magicLinkTokenMapper.invalidateByEmail(email);

    String rawToken = generateRawToken();
    String tokenHash = sha256Hex(rawToken);
    OffsetDateTime expiresAt = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(TOKEN_EXPIRY_MINUTES);

    magicLinkTokenMapper.insert(email, tokenHash, expiresAt);

    String magicLinkUrl = properties.baseUrl() + "/login/verify?token=" + rawToken;
    String subject = messageSource.getMessage("magicLink.emailSubject", null, Locale.JAPANESE);
    try {
      sesEmailSender.sendMagicLink(email, subject, magicLinkUrl);
    } catch (RuntimeException e) {
      log.error("Failed to send magic link email to {}", email, e);
    }
  }

  /**
   * トークンを検証し、対応する認証ユーザーを返す。
   *
   * <p>トークンの消費はアトミックな UPDATE で行い、二重使用を防止する。
   *
   * @param rawToken URL に含まれる生トークン
   * @return 認証ユーザー情報
   * @throws InvalidTokenException トークンが無効・期限切れ・使用済みの場合
   */
  @Transactional
  AuthUser verifyToken(String rawToken) {
    String tokenHash = sha256Hex(rawToken);

    int consumed = magicLinkTokenMapper.consumeToken(tokenHash);
    if (consumed == 0) {
      throw new InvalidTokenException("Token is invalid, expired, or already used");
    }

    MagicLinkToken token = magicLinkTokenMapper.findByTokenHash(tokenHash);
    if (token == null) {
      throw new InvalidTokenException("Token not found after consumption");
    }

    AuthUser authUser = authUserMapper.findByEmail(token.email());
    if (authUser == null || !authUser.enabled()) {
      throw new InvalidTokenException("User not found or disabled");
    }

    return authUser;
  }

  private String generateRawToken() {
    byte[] bytes = new byte[TOKEN_BYTES];
    SECURE_RANDOM.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  private String sha256Hex(String input) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
      StringBuilder hexString = new StringBuilder(64);
      for (byte b : hash) {
        String hex = Integer.toHexString(0xff & b);
        if (hex.length() == 1) {
          hexString.append('0');
        }
        hexString.append(hex);
      }
      return hexString.toString();
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 algorithm not available", e);
    }
  }
}
