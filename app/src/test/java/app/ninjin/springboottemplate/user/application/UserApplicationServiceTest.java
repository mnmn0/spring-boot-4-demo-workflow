package app.ninjin.springboottemplate.user.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import app.ninjin.springboottemplate.user.application.port.in.UserListItem;
import app.ninjin.springboottemplate.user.application.port.out.UserRepository;
import app.ninjin.springboottemplate.user.domain.EmailAlreadyExistsException;
import app.ninjin.springboottemplate.user.domain.User;
import app.ninjin.springboottemplate.user.domain.UserNotFoundException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserApplicationServiceTest {

  @Mock UserRepository userRepository;

  @Mock PasswordEncoder passwordEncoder;

  @InjectMocks UserApplicationService userApplicationService;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private User user(Long id, String name, String email) {
    return new User(id, name, email, "hashed", null, null, "USER", true, NOW, NOW);
  }

  private UserListItem listItem(Long id, String name, String email) {
    return new UserListItem(id, name, email, null, null, null, null, "USER", true, NOW);
  }

  // ---------- findAll ----------

  @Test
  @DisplayName("全件取得でリポジトリの結果をそのまま返すこと")
  void findAll_returns_repository_result() {
    var items = List.of(listItem(1L, "Alice", "alice@example.com"));
    given(userRepository.findAllWithOrganization()).willReturn(items);

    assertThat(userApplicationService.findAll()).isEqualTo(items);
  }

  // ---------- findById ----------

  @Test
  @DisplayName("ユーザーが存在する場合、Optionalに包んで返すこと")
  void findById_returns_user_when_found() {
    var u = user(1L, "Alice", "alice@example.com");
    given(userRepository.findById(1L)).willReturn(Optional.of(u));

    assertThat(userApplicationService.findById(1L)).hasValue(u);
  }

  @Test
  @DisplayName("ユーザーが存在しない場合、空のOptionalを返すこと")
  void findById_returns_empty_when_not_found() {
    given(userRepository.findById(99L)).willReturn(Optional.empty());

    assertThat(userApplicationService.findById(99L)).isEmpty();
  }

  // ---------- create ----------

  @Test
  @DisplayName("ユーザーを作成し、パスワードをハッシュ化して返すこと")
  void create_hashes_password_and_returns_user() {
    given(userRepository.existsByEmail("alice@example.com")).willReturn(false);
    given(passwordEncoder.encode("raw")).willReturn("hashed");
    given(userRepository.insert("Alice", "alice@example.com", "hashed", null, null, "USER"))
        .willReturn(1L);
    var created = user(1L, "Alice", "alice@example.com");
    given(userRepository.findById(1L)).willReturn(Optional.of(created));

    var result =
        userApplicationService.create("Alice", "alice@example.com", "raw", null, null, "USER");

    assertThat(result).isEqualTo(created);
    then(passwordEncoder).should().encode("raw");
    then(userRepository)
        .should()
        .insert("Alice", "alice@example.com", "hashed", null, null, "USER");
  }

  @Test
  @DisplayName("メールアドレスが既に存在する場合、作成時に例外をスローすること")
  void create_throws_when_email_already_exists() {
    given(userRepository.existsByEmail("dup@example.com")).willReturn(true);

    assertThatThrownBy(
            () ->
                userApplicationService.create("Bob", "dup@example.com", "raw", null, null, "USER"))
        .isInstanceOf(EmailAlreadyExistsException.class);
  }

  // ---------- update ----------

  @Test
  @DisplayName("ユーザー情報を更新して返すこと")
  void update_returns_updated_user() {
    var existing = user(1L, "Alice", "alice@example.com");
    var updated = user(1L, "Alice Updated", "newalice@example.com");

    given(userRepository.findById(1L))
        .willReturn(Optional.of(existing))
        .willReturn(Optional.of(updated));
    given(userRepository.existsByEmailExcludingId("newalice@example.com", 1L)).willReturn(false);

    var result =
        userApplicationService.update(
            1L, "Alice Updated", "newalice@example.com", null, null, "USER");

    assertThat(result).isEqualTo(updated);
    then(userRepository)
        .should()
        .update(1L, "Alice Updated", "newalice@example.com", null, null, "USER");
  }

  @Test
  @DisplayName("存在しないユーザーを更新しようとすると例外をスローすること")
  void update_throws_when_user_not_found() {
    given(userRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(
            () ->
                userApplicationService.update(99L, "Name", "email@example.com", null, null, "USER"))
        .isInstanceOf(UserNotFoundException.class);
  }

  @Test
  @DisplayName("メールアドレスが他のユーザーに使われている場合、更新時に例外をスローすること")
  void update_throws_when_email_taken_by_another() {
    var existing = user(1L, "Alice", "alice@example.com");
    given(userRepository.findById(1L)).willReturn(Optional.of(existing));
    given(userRepository.existsByEmailExcludingId("taken@example.com", 1L)).willReturn(true);

    assertThatThrownBy(
            () ->
                userApplicationService.update(1L, "Alice", "taken@example.com", null, null, "USER"))
        .isInstanceOf(EmailAlreadyExistsException.class);
  }

  // ---------- resetPassword ----------

  @Test
  @DisplayName("パスワードをハッシュ化してリセットすること")
  void resetPassword_hashes_and_updates() {
    var existing = user(1L, "Alice", "alice@example.com");
    given(userRepository.findById(1L)).willReturn(Optional.of(existing));
    given(passwordEncoder.encode("newpass")).willReturn("newhash");

    userApplicationService.resetPassword(1L, "newpass");

    then(passwordEncoder).should().encode("newpass");
    then(userRepository).should().updatePassword(1L, "newhash");
  }

  @Test
  @DisplayName("存在しないユーザーのパスワードリセットで例外をスローすること")
  void resetPassword_throws_when_user_not_found() {
    given(userRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> userApplicationService.resetPassword(99L, "newpass"))
        .isInstanceOf(UserNotFoundException.class);
  }

  // ---------- toggleEnabled ----------

  @Test
  @DisplayName("有効なユーザーを無効に切り替えること")
  void toggleEnabled_disables_enabled_user() {
    var existing = user(1L, "Alice", "alice@example.com");
    given(userRepository.findById(1L)).willReturn(Optional.of(existing));

    userApplicationService.toggleEnabled(1L);

    then(userRepository).should().updateEnabled(1L, false);
  }

  @Test
  @DisplayName("存在しないユーザーのトグルで例外をスローすること")
  void toggleEnabled_throws_when_user_not_found() {
    given(userRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> userApplicationService.toggleEnabled(99L))
        .isInstanceOf(UserNotFoundException.class);
  }
}
