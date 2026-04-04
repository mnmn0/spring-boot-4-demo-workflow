package app.ninjin.springboottemplate.auth;

import java.time.OffsetDateTime;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** マジックリンクトークンのデータアクセス。 */
@Mapper
interface MagicLinkTokenMapper {

  /**
   * トークンを登録する。
   *
   * @param email メールアドレス
   * @param tokenHash SHA-256 ハッシュ化されたトークン
   * @param expiresAt 有効期限
   */
  void insert(
      @Param("email") String email,
      @Param("tokenHash") String tokenHash,
      @Param("expiresAt") OffsetDateTime expiresAt);

  /**
   * トークンハッシュで検索する。見つからない場合は {@code null} を返す。
   *
   * @param tokenHash SHA-256 ハッシュ化されたトークン
   * @return トークン情報。見つからない場合は {@code null}
   */
  @Nullable MagicLinkToken findByTokenHash(@Param("tokenHash") String tokenHash);

  /**
   * トークンをアトミックに消費する。未使用かつ有効期限内のトークンのみ消費される。
   *
   * @param tokenHash SHA-256 ハッシュ化されたトークン
   * @return 消費された行数（0 または 1）
   */
  int consumeToken(@Param("tokenHash") String tokenHash);

  /**
   * 指定メールアドレスの未使用トークンを無効化する。
   *
   * @param email メールアドレス
   */
  void invalidateByEmail(@Param("email") String email);
}
