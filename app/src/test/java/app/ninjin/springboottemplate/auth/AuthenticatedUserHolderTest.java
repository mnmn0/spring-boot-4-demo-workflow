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
}
