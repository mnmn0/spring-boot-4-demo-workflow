package app.ninjin.springboottemplate.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

  @Mock AuthUserMapper authUserMapper;

  @InjectMocks CustomUserDetailsService customUserDetailsService;

  @Test
  @DisplayName("ユーザーが存在する場合、ROLE_USERを持つUserDetailsを返すこと")
  void loadUserByUsername_returns_user_details_when_found() {
    var authUser = new AuthUser(1L, "alice@example.com", "$2a$10$hashedpassword", "USER", true);
    given(authUserMapper.findByEmail("alice@example.com")).willReturn(authUser);

    var result = customUserDetailsService.loadUserByUsername("alice@example.com");

    assertThat(result.getUsername()).isEqualTo("alice@example.com");
    assertThat(result.getPassword()).isEqualTo("$2a$10$hashedpassword");
    assertThat(result.getAuthorities()).anyMatch(a -> a.getAuthority().equals("ROLE_USER"));
  }

  @Test
  @DisplayName("ユーザーが存在しない場合、UsernameNotFoundExceptionを投げること")
  void loadUserByUsername_throws_when_not_found() {
    given(authUserMapper.findByEmail("unknown@example.com")).willReturn(null);

    assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername("unknown@example.com"))
        .isInstanceOf(UsernameNotFoundException.class);
  }
}
