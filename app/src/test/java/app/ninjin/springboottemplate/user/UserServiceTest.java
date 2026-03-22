package app.ninjin.springboottemplate.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock UserMapper userMapper;

  @InjectMocks UserService userService;

  @Test
  @DisplayName("全件取得でMapperの結果をそのまま返すこと")
  void findAll_returns_mapper_result() {
    var users = List.of(new User(1L, "Alice", "alice@example.com", OffsetDateTime.now()));
    given(userMapper.findAll()).willReturn(users);

    assertThat(userService.findAll()).isEqualTo(users);
  }

  @Test
  @DisplayName("ユーザーが存在する場合、Optionalに包んで返すこと")
  void findById_returns_user_when_found() {
    var user = new User(1L, "Alice", "alice@example.com", OffsetDateTime.now());
    given(userMapper.findById(1L)).willReturn(user);

    assertThat(userService.findById(1L)).hasValue(user);
  }

  @Test
  @DisplayName("ユーザーが存在しない場合、空のOptionalを返すこと")
  void findById_returns_empty_when_not_found() {
    given(userMapper.findById(99L)).willReturn(null);

    assertThat(userService.findById(99L)).isEmpty();
  }
}
