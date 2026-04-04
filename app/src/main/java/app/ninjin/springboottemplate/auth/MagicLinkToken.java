package app.ninjin.springboottemplate.auth;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * マジックリンクトークンの DB 行マッピング。
 *
 * @param id トークン ID
 * @param email 送信先メールアドレス
 * @param tokenHash SHA-256 ハッシュ化されたトークン
 * @param expiresAt 有効期限
 * @param usedAt 使用日時（未使用の場合 {@code null}）
 * @param createdAt 作成日時
 */
record MagicLinkToken(
    Long id,
    String email,
    String tokenHash,
    OffsetDateTime expiresAt,
    @Nullable OffsetDateTime usedAt,
    OffsetDateTime createdAt) {}
