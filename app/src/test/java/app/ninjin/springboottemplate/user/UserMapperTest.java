package app.ninjin.springboottemplate.user;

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
class UserMapperTest {

  @Autowired UserMapper userMapper;

  @Test
  @DisplayName("挿入したユーザーを全件取得できること")
  void findAll_returns_inserted_users() {
    userMapper.insert("Alice", "alice@example.com");

    var users = userMapper.findAll();

    assertThat(users).anyMatch(u -> u.name().equals("Alice"));
  }

  @Test
  @DisplayName("存在するIDでユーザーを取得できること")
  void findById_returns_user_when_found() {
    userMapper.insert("Bob", "bob@example.com");
    var all = userMapper.findAll();
    var inserted = all.stream().filter(u -> u.name().equals("Bob")).findFirst().orElseThrow();

    var result = userMapper.findById(inserted.id());

    assertThat(result).isNotNull();
    assertThat(result.name()).isEqualTo("Bob");
  }

  @Test
  @DisplayName("存在しないIDを指定した場合、nullを返すこと")
  void findById_returns_null_when_not_found() {
    assertThat(userMapper.findById(99999L)).isNull();
  }
}
