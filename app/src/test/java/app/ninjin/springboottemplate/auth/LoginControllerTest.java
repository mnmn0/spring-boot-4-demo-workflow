package app.ninjin.springboottemplate.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(LoginController.class)
@Import(SecurityConfig.class)
class LoginControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean MagicLinkService magicLinkService;
  @MockitoBean SesEmailSender sesEmailSender;
  @MockitoBean MagicLinkTokenMapper magicLinkTokenMapper;
  @MockitoBean AuthUserMapper authUserMapper;

  @Test
  @DisplayName("ログイン画面が200で表示されること")
  void login_page_returns_200() throws Exception {
    mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
  }
}
