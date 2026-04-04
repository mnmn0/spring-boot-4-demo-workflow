package app.ninjin.springboottemplate.auth;

import static org.assertj.core.api.Assertions.assertThat;

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class MagicLinkTokenMapperTest {

  @Autowired MagicLinkTokenMapper magicLinkTokenMapper;

  @Test
  @DisplayName("トークンを挿入してハッシュで検索できること")
  void insert_and_find_by_token_hash() {
    var expiresAt = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(15);
    magicLinkTokenMapper.insert("test@example.com", "abc123hash", expiresAt);

    var result = magicLinkTokenMapper.findByTokenHash("abc123hash");

    assertThat(result).isNotNull();
    assertThat(result.email()).isEqualTo("test@example.com");
    assertThat(result.tokenHash()).isEqualTo("abc123hash");
    assertThat(result.usedAt()).isNull();
  }

  @Test
  @DisplayName("存在しないハッシュの場合、nullを返すこと")
  void findByTokenHash_returns_null_when_not_found() {
    assertThat(magicLinkTokenMapper.findByTokenHash("nonexistent")).isNull();
  }

  @Test
  @DisplayName("未使用かつ有効期限内のトークンをアトミックに消費できること")
  void consumeToken_marks_used_atomically() {
    var expiresAt = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(15);
    magicLinkTokenMapper.insert("test@example.com", "consume-hash", expiresAt);

    var consumed = magicLinkTokenMapper.consumeToken("consume-hash");

    assertThat(consumed).isEqualTo(1);

    var result = magicLinkTokenMapper.findByTokenHash("consume-hash");
    assertThat(result).isNotNull();
    assertThat(result.usedAt()).isNotNull();
  }

  @Test
  @DisplayName("既に消費済みのトークンは再消費できないこと")
  void consumeToken_returns_zero_for_already_used() {
    var expiresAt = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(15);
    magicLinkTokenMapper.insert("test@example.com", "used-hash", expiresAt);
    magicLinkTokenMapper.consumeToken("used-hash");

    var consumed = magicLinkTokenMapper.consumeToken("used-hash");

    assertThat(consumed).isEqualTo(0);
  }

  @Test
  @DisplayName("期限切れのトークンは消費できないこと")
  void consumeToken_returns_zero_for_expired() {
    var expiresAt = OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(1);
    magicLinkTokenMapper.insert("test@example.com", "expired-hash", expiresAt);

    var consumed = magicLinkTokenMapper.consumeToken("expired-hash");

    assertThat(consumed).isEqualTo(0);
  }

  @Test
  @DisplayName("同一メールアドレスの未使用トークンを無効化できること")
  void invalidateByEmail_marks_unused_tokens_as_used() {
    var expiresAt = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(15);
    magicLinkTokenMapper.insert("test@example.com", "hash1", expiresAt);
    magicLinkTokenMapper.insert("test@example.com", "hash2", expiresAt);

    magicLinkTokenMapper.invalidateByEmail("test@example.com");

    assertThat(magicLinkTokenMapper.consumeToken("hash1")).isEqualTo(0);
    assertThat(magicLinkTokenMapper.consumeToken("hash2")).isEqualTo(0);
  }
}
