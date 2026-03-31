package app.ninjin.springboottemplate.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticatedUserHolderTest {

  private final AuthenticatedUserHolder holder = new AuthenticatedUserHolder();

  @AfterEach
  void clearSecurityContext() {
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("認証済みの場合、メールアドレスを返すこと")
  void getCurrentUserEmail_returns_email_when_authenticated() {
    var auth = new UsernamePasswordAuthenticationToken("alice@example.com", null);
    SecurityContextHolder.getContext().setAuthentication(auth);

    assertThat(holder.getCurrentUserEmail()).isEqualTo("alice@example.com");
  }

  @Test
  @DisplayName("未認証の場合、IllegalStateExceptionを投げること")
  void getCurrentUserEmail_throws_when_not_authenticated() {
    assertThatThrownBy(holder::getCurrentUserEmail).isInstanceOf(IllegalStateException.class);
  }

  @Test
  @DisplayName("匿名ユーザーの場合、IllegalStateExceptionを投げること")
  void getCurrentUserEmail_throws_when_anonymous() {
    var anonymous =
        new AnonymousAuthenticationToken(
            "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));
    SecurityContextHolder.getContext().setAuthentication(anonymous);

    assertThatThrownBy(holder::getCurrentUserEmail).isInstanceOf(IllegalStateException.class);
  }

  @Test
  @DisplayName("AuthUserDetailsプリンシパルの場合、ユーザーIDを返すこと")
  void getCurrentUserId_returns_id_when_auth_user_details() {
    var details =
        new AuthUserDetails(
            42L,
            "alice@example.com",
            "hashed",
            true,
            List.of(new SimpleGrantedAuthority("ROLE_USER")));
    var auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
    SecurityContextHolder.getContext().setAuthentication(auth);

    assertThat(holder.getCurrentUserId()).isEqualTo(42L);
  }

  @Test
  @DisplayName("未認証の場合、getCurrentUserIdがIllegalStateExceptionを投げること")
  void getCurrentUserId_throws_when_not_authenticated() {
    assertThatThrownBy(holder::getCurrentUserId).isInstanceOf(IllegalStateException.class);
  }

  @Test
  @DisplayName("プリンシパルがAuthUserDetailsでない場合、getCurrentUserIdがIllegalStateExceptionを投げること")
  void getCurrentUserId_throws_when_not_auth_user_details() {
    var auth = new UsernamePasswordAuthenticationToken("alice@example.com", null);
    SecurityContextHolder.getContext().setAuthentication(auth);

    assertThatThrownBy(holder::getCurrentUserId).isInstanceOf(IllegalStateException.class);
  }

  @Test
  @DisplayName("無効化されたユーザーの場合、getCurrentUserIdがIllegalStateExceptionを投げること")
  void getCurrentUserId_throws_when_user_disabled() {
    var details =
        new AuthUserDetails(
            42L,
            "disabled@example.com",
            "hashed",
            false,
            List.of(new SimpleGrantedAuthority("ROLE_USER")));
    var auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
    SecurityContextHolder.getContext().setAuthentication(auth);

    assertThatThrownBy(holder::getCurrentUserId).isInstanceOf(IllegalStateException.class);
  }

  @Test
  @DisplayName("ROLE_ADMINの場合、isCurrentUserAdminがtrueを返すこと")
  void isCurrentUserAdmin_returns_true_when_admin() {
    var details =
        new AuthUserDetails(
            1L,
            "admin@example.com",
            "hashed",
            true,
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    var auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
    SecurityContextHolder.getContext().setAuthentication(auth);

    assertThat(holder.isCurrentUserAdmin()).isTrue();
  }

  @Test
  @DisplayName("ROLE_USERの場合、isCurrentUserAdminがfalseを返すこと")
  void isCurrentUserAdmin_returns_false_when_not_admin() {
    var details =
        new AuthUserDetails(
            1L,
            "user@example.com",
            "hashed",
            true,
            List.of(new SimpleGrantedAuthority("ROLE_USER")));
    var auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
    SecurityContextHolder.getContext().setAuthentication(auth);

    assertThat(holder.isCurrentUserAdmin()).isFalse();
  }

  @Test
  @DisplayName("未認証の場合、isCurrentUserAdminがfalseを返すこと")
  void isCurrentUserAdmin_returns_false_when_not_authenticated() {
    assertThat(holder.isCurrentUserAdmin()).isFalse();
  }
}
