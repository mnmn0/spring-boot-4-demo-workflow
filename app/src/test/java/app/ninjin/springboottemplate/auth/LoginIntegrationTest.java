package app.ninjin.springboottemplate.auth;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoginIntegrationTest {

  @Autowired MockMvc mockMvc;
  @Autowired AuthUserMapper authUserMapper;
  @Autowired PasswordEncoder passwordEncoder;

  @BeforeEach
  void setUp() {
    var hash = passwordEncoder.encode("password123");
    authUserMapper.insertWithPassword("Test User", "test@example.com", hash, "USER");
  }

  @Test
  @DisplayName("正しいメールアドレスとパスワードでログインできること")
  void login_with_valid_credentials_redirects_to_home() throws Exception {
    mockMvc
        .perform(
            post("/login")
                .param("username", "test@example.com")
                .param("password", "password123")
                .with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications"));
  }

  @Test
  @DisplayName("パスワードが間違っている場合、ログインに失敗すること")
  void login_with_wrong_password_redirects_to_login_error() throws Exception {
    mockMvc
        .perform(
            post("/login")
                .param("username", "test@example.com")
                .param("password", "wrongpassword")
                .with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login?error"));
  }

  @Test
  @DisplayName("存在しないユーザーでログインに失敗すること")
  void login_with_unknown_user_redirects_to_login_error() throws Exception {
    mockMvc
        .perform(
            post("/login")
                .param("username", "unknown@example.com")
                .param("password", "password123")
                .with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login?error"));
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
