package app.ninjin.springboottemplate.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock UserMapper userMapper;

  @Mock PasswordEncoder passwordEncoder;

  @InjectMocks UserService userService;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private User user(Long id, String name, String email) {
    return new User(id, name, email, "hashed", null, null, "ROLE_USER", true, NOW, NOW);
  }

  private UserListItem listItem(Long id, String name, String email) {
    return new UserListItem(id, name, email, null, null, null, null, "ROLE_USER", true, NOW);
  }

  // ---------- findAll ----------

  @Test
  @DisplayName("全件取得でMapperの結果をそのまま返すこと")
  void findAll_returns_mapper_result() {
    var items = List.of(listItem(1L, "Alice", "alice@example.com"));
    given(userMapper.findAllWithOrganization()).willReturn(items);

    assertThat(userService.findAll()).isEqualTo(items);
  }

  // ---------- findById ----------

  @Test
  @DisplayName("ユーザーが存在する場合、Optionalに包んで返すこと")
  void findById_returns_user_when_found() {
    var u = user(1L, "Alice", "alice@example.com");
    given(userMapper.findById(1L)).willReturn(u);

    assertThat(userService.findById(1L)).hasValue(u);
  }

  @Test
  @DisplayName("ユーザーが存在しない場合、空のOptionalを返すこと")
  void findById_returns_empty_when_not_found() {
    given(userMapper.findById(99L)).willReturn(null);

    assertThat(userService.findById(99L)).isEmpty();
  }

  // ---------- create ----------

  @Test
  @DisplayName("ユーザーを作成し、パスワードをハッシュ化して返すこと")
  void create_hashes_password_and_returns_user() {
    given(userMapper.existsByEmail("alice@example.com")).willReturn(false);
    given(passwordEncoder.encode("raw")).willReturn("hashed");
    given(userMapper.insert("Alice", "alice@example.com", "hashed", null, null, "ROLE_USER"))
        .willReturn(1L);
    var created = user(1L, "Alice", "alice@example.com");
    given(userMapper.findById(1L)).willReturn(created);

    var result = userService.create("Alice", "alice@example.com", "raw", null, null, "ROLE_USER");

    assertThat(result).isEqualTo(created);
    then(passwordEncoder).should().encode("raw");
    then(userMapper)
        .should()
        .insert("Alice", "alice@example.com", "hashed", null, null, "ROLE_USER");
  }

  @Test
  @DisplayName("メールアドレスが既に存在する場合、作成時に例外をスローすること")
  void create_throws_when_email_already_exists() {
    given(userMapper.existsByEmail("dup@example.com")).willReturn(true);

    assertThatThrownBy(
            () -> userService.create("Bob", "dup@example.com", "raw", null, null, "ROLE_USER"))
        .isInstanceOf(EmailAlreadyExistsException.class);
  }

  // ---------- update ----------

  @Test
  @DisplayName("ユーザー情報を更新して返すこと")
  void update_returns_updated_user() {
    var existing = user(1L, "Alice", "alice@example.com");
    var updated = user(1L, "Alice Updated", "newalice@example.com");

    given(userMapper.findById(1L)).willReturn(existing).willReturn(updated);
    given(userMapper.existsByEmailExcludingId("newalice@example.com", 1L)).willReturn(false);

    var result =
        userService.update(1L, "Alice Updated", "newalice@example.com", null, null, "ROLE_USER");

    assertThat(result).isEqualTo(updated);
    then(userMapper)
        .should()
        .update(1L, "Alice Updated", "newalice@example.com", null, null, "ROLE_USER");
  }

  @Test
  @DisplayName("存在しないユーザーを更新しようとすると例外をスローすること")
  void update_throws_when_user_not_found() {
    given(userMapper.findById(99L)).willReturn(null);

    assertThatThrownBy(
            () -> userService.update(99L, "Name", "email@example.com", null, null, "ROLE_USER"))
        .isInstanceOf(UserNotFoundException.class);
  }

  @Test
  @DisplayName("メールアドレスが他のユーザーに使われている場合、更新時に例外をスローすること")
  void update_throws_when_email_taken_by_another() {
    var existing = user(1L, "Alice", "alice@example.com");
    given(userMapper.findById(1L)).willReturn(existing);
    given(userMapper.existsByEmailExcludingId("taken@example.com", 1L)).willReturn(true);

    assertThatThrownBy(
            () -> userService.update(1L, "Alice", "taken@example.com", null, null, "ROLE_USER"))
        .isInstanceOf(EmailAlreadyExistsException.class);
  }

  // ---------- resetPassword ----------

  @Test
  @DisplayName("パスワードをハッシュ化してリセットすること")
  void resetPassword_hashes_and_updates() {
    var existing = user(1L, "Alice", "alice@example.com");
    given(userMapper.findById(1L)).willReturn(existing);
    given(passwordEncoder.encode("newpass")).willReturn("newhash");

    userService.resetPassword(1L, "newpass");

    then(passwordEncoder).should().encode("newpass");
    then(userMapper).should().updatePassword(1L, "newhash");
  }

  @Test
  @DisplayName("存在しないユーザーのパスワードリセットで例外をスローすること")
  void resetPassword_throws_when_user_not_found() {
    given(userMapper.findById(99L)).willReturn(null);

    assertThatThrownBy(() -> userService.resetPassword(99L, "newpass"))
        .isInstanceOf(UserNotFoundException.class);
  }

  // ---------- toggleEnabled ----------

  @Test
  @DisplayName("有効なユーザーを無効に切り替えること")
  void toggleEnabled_disables_enabled_user() {
    var existing = user(1L, "Alice", "alice@example.com");
    given(userMapper.findById(1L)).willReturn(existing);

    userService.toggleEnabled(1L);

    then(userMapper).should().updateEnabled(1L, false);
  }

  @Test
  @DisplayName("存在しないユーザーのトグルで例外をスローすること")
  void toggleEnabled_throws_when_user_not_found() {
    given(userMapper.findById(99L)).willReturn(null);

    assertThatThrownBy(() -> userService.toggleEnabled(99L))
        .isInstanceOf(UserNotFoundException.class);
  }
}
