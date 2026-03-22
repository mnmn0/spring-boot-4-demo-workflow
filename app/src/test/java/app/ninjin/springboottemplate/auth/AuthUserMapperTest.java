package app.ninjin.springboottemplate.auth;

import static org.assertj.core.api.Assertions.assertThat;

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class AuthUserMapperTest {

  @Autowired AuthUserMapper authUserMapper;

  @Test
  @DisplayName("メールアドレスでユーザーを取得できること")
  void findByEmail_returns_user_when_found() {
    authUserMapper.insertWithPassword("Alice", "alice@example.com", "$2a$10$dummyhash", "USER");

    var result = authUserMapper.findByEmail("alice@example.com");

    assertThat(result).isNotNull();
    assertThat(result.email()).isEqualTo("alice@example.com");
    assertThat(result.passwordHash()).isEqualTo("$2a$10$dummyhash");
    assertThat(result.role()).isEqualTo("USER");
    assertThat(result.enabled()).isTrue();
  }

  @Test
  @DisplayName("存在しないメールアドレスの場合、nullを返すこと")
  void findByEmail_returns_null_when_not_found() {
    assertThat(authUserMapper.findByEmail("nonexistent@example.com")).isNull();
  }
}
