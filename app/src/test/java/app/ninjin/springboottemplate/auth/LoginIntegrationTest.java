package app.ninjin.springboottemplate.auth;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoginIntegrationTest {

  @Autowired MockMvc mockMvc;
  @Autowired AuthUserMapper authUserMapper;
  @MockitoBean SesEmailSender sesEmailSender;

  @BeforeEach
  void setUp() {
    authUserMapper.insert("Test User", "test@example.com", "USER");
  }

  @Test
  @DisplayName("マジックリンクリクエストが常にsent画面にリダイレクトすること")
  void request_magic_link_redirects_to_sent() throws Exception {
    mockMvc
        .perform(post("/login/magic-link").param("email", "test@example.com").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login?sent"));
  }

  @Test
  @DisplayName("存在しないメールでもsent画面にリダイレクトすること")
  void request_magic_link_for_unknown_email_redirects_to_sent() throws Exception {
    mockMvc
        .perform(post("/login/magic-link").param("email", "unknown@example.com").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login?sent"));
  }

  @Test
  @DisplayName("トークン確認画面が表示されること")
  void verify_page_shows_confirmation() throws Exception {
    mockMvc
        .perform(get("/login/verify").param("token", "dummy-token"))
        .andExpect(status().isOk())
        .andExpect(view().name("login-verify"));
  }

  @Test
  @DisplayName("無効なトークンでPOSTするとログイン画面にリダイレクトされること")
  void verify_with_invalid_token_redirects_to_login() throws Exception {
    mockMvc
        .perform(post("/login/verify").param("token", "invalid-token").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login?tokenError"));
  }

  @Test
  @DisplayName("未認証ユーザーが保護されたページにアクセスするとログイン画面にリダイレクトされること")
  void unauthenticated_user_redirected_to_login() throws Exception {
    mockMvc
        .perform(get("/"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));
  }
}
