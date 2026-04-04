package app.ninjin.springboottemplate.user.adapter.in.web;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.ninjin.springboottemplate.auth.AuthUserMapper;
import app.ninjin.springboottemplate.auth.SecurityConfig;
import app.ninjin.springboottemplate.user.application.port.in.UserListItem;
import app.ninjin.springboottemplate.user.application.port.in.UserUseCase;
import app.ninjin.springboottemplate.user.domain.User;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserApiController.class)
@Import(SecurityConfig.class)
class UserApiControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean AuthUserMapper authUserMapper;
  @MockitoBean UserUseCase userUseCase;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  @WithMockUser(roles = "ADMIN")
  @DisplayName("ユーザー一覧取得で200が返ること")
  void findAll_returns_200() throws Exception {
    given(userUseCase.findAll())
        .willReturn(
            List.of(
                new UserListItem(
                    1L, "Alice", "alice@example.com", null, null, null, null, "USER", true, NOW)));

    mockMvc
        .perform(get("/api/users"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("Alice"));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  @DisplayName("存在するIDを指定した場合、200が返ること")
  void findById_returns_200_when_found() throws Exception {
    given(userUseCase.findById(1L))
        .willReturn(
            Optional.of(
                new User(
                    1L,
                    "Alice",
                    "alice@example.com",
                    "hashed",
                    null,
                    null,
                    "USER",
                    true,
                    NOW,
                    NOW)));

    mockMvc
        .perform(get("/api/users/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Alice"));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  @DisplayName("存在しないIDを指定した場合、404が返ること")
  void findById_returns_404_when_not_found() throws Exception {
    given(userUseCase.findById(99L)).willReturn(Optional.empty());

    mockMvc.perform(get("/api/users/99")).andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser
  @DisplayName("ADMIN以外のユーザーはアクセスが拒否されること")
  void non_admin_user_is_forbidden() throws Exception {
    mockMvc.perform(get("/api/users")).andExpect(status().isForbidden());
  }
}
