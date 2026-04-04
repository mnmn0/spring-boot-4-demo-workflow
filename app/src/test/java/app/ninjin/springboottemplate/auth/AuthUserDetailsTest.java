package app.ninjin.springboottemplate.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

class AuthUserDetailsTest {

  @Test
  @DisplayName("ユーザーIDを保持すること")
  void holds_user_id() {
    var details =
        new AuthUserDetails(
            42L,
            "alice@example.com",
            "hashed",
            true,
            List.of(new SimpleGrantedAuthority("ROLE_USER")));

    assertThat(details.getUserId()).isEqualTo(42L);
  }

  @Test
  @DisplayName("UserDetailsとして機能すること")
  void works_as_user_details() {
    var details =
        new AuthUserDetails(
            1L,
            "bob@example.com",
            "hashed",
            true,
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

    assertThat(details.getUsername()).isEqualTo("bob@example.com");
    assertThat(details.getPassword()).isEqualTo("hashed");
    assertThat(details.isEnabled()).isTrue();
    assertThat(details.getAuthorities()).hasSize(1);
    assertThat(details.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_ADMIN");
  }

  @Test
  @DisplayName("無効ユーザーの場合、isEnabledがfalseを返すこと")
  void disabled_user() {
    var details =
        new AuthUserDetails(
            1L,
            "disabled@example.com",
            "hashed",
            false,
            List.of(new SimpleGrantedAuthority("ROLE_USER")));

    assertThat(details.isEnabled()).isFalse();
  }
}
