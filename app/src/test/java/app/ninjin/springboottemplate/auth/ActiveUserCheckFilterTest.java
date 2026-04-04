package app.ninjin.springboottemplate.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class ActiveUserCheckFilterTest {

  @Mock AuthUserMapper authUserMapper;

  @AfterEach
  void clearSecurityContext() {
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("有効なユーザーの場合、フィルタチェーンが続行されること")
  void allows_enabled_user() throws Exception {
    var filter = new ActiveUserCheckFilter(authUserMapper);
    var details = createDetails(1L, "alice@example.com", true);
    setAuthentication(details);
    given(authUserMapper.findByEmail("alice@example.com"))
        .willReturn(new AuthUser(1L, "alice@example.com", "hashed", "USER", true));

    var request = new MockHttpServletRequest();
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();

    filter.doFilterInternal(request, response, chain);

    assertThat(chain.getRequest()).isNotNull();
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
  }

  @Test
  @DisplayName("DBで無効化されたユーザーの場合、セキュリティコンテキストがクリアされリダイレクトされること")
  void rejects_disabled_user() throws Exception {
    var filter = new ActiveUserCheckFilter(authUserMapper);
    var details = createDetails(1L, "alice@example.com", true);
    setAuthentication(details);
    given(authUserMapper.findByEmail("alice@example.com"))
        .willReturn(new AuthUser(1L, "alice@example.com", "hashed", "USER", false));

    var request = new MockHttpServletRequest();
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();

    filter.doFilterInternal(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    assertThat(response.getRedirectedUrl()).isEqualTo("/login?disabled");
    assertThat(chain.getRequest()).isNull();
  }

  @Test
  @DisplayName("DBでユーザーが見つからない場合、セキュリティコンテキストがクリアされること")
  void rejects_deleted_user() throws Exception {
    var filter = new ActiveUserCheckFilter(authUserMapper);
    var details = createDetails(1L, "gone@example.com", true);
    setAuthentication(details);
    given(authUserMapper.findByEmail("gone@example.com")).willReturn(null);

    var request = new MockHttpServletRequest();
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();

    filter.doFilterInternal(request, response, chain);

    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    assertThat(response.getRedirectedUrl()).isEqualTo("/login?disabled");
  }

  @Test
  @DisplayName("AuthUserDetails以外のプリンシパルの場合、フィルタチェーンが続行されること")
  void skips_non_auth_user_details_principal() throws Exception {
    var filter = new ActiveUserCheckFilter(authUserMapper);
    var auth = new UsernamePasswordAuthenticationToken("anonymous@example.com", null);
    SecurityContextHolder.getContext().setAuthentication(auth);

    var request = new MockHttpServletRequest();
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();

    filter.doFilterInternal(request, response, chain);

    assertThat(chain.getRequest()).isNotNull();
  }

  @Test
  @DisplayName("未認証の場合、フィルタチェーンが続行されること")
  void skips_unauthenticated() throws Exception {
    var filter = new ActiveUserCheckFilter(authUserMapper);

    var request = new MockHttpServletRequest();
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();

    filter.doFilterInternal(request, response, chain);

    assertThat(chain.getRequest()).isNotNull();
  }

  private AuthUserDetails createDetails(Long id, String email, boolean enabled) {
    return new AuthUserDetails(
        id, email, "hashed", enabled, List.of(new SimpleGrantedAuthority("ROLE_USER")));
  }

  private void setAuthentication(AuthUserDetails details) {
    var auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
    SecurityContextHolder.getContext().setAuthentication(auth);
  }
}
