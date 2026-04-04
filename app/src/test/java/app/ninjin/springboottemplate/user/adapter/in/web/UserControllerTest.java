package app.ninjin.springboottemplate.user.adapter.in.web;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import app.ninjin.springboottemplate.auth.AuthUserMapper;
import app.ninjin.springboottemplate.auth.SecurityConfig;
import app.ninjin.springboottemplate.organization.application.port.in.DepartmentDto;
import app.ninjin.springboottemplate.organization.application.port.in.DepartmentUseCase;
import app.ninjin.springboottemplate.organization.application.port.in.PositionDto;
import app.ninjin.springboottemplate.organization.application.port.in.PositionUseCase;
import app.ninjin.springboottemplate.user.application.port.in.UserListItem;
import app.ninjin.springboottemplate.user.application.port.in.UserUseCase;
import app.ninjin.springboottemplate.user.domain.User;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean AuthUserMapper authUserMapper;
  @MockitoBean UserUseCase userUseCase;
  @MockitoBean DepartmentUseCase departmentUseCase;
  @MockitoBean PositionUseCase positionUseCase;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  @WithMockUser(roles = "ADMIN")
  @DisplayName("ユーザー一覧ページが表示され、モデルにusers/departments/positionsが含まれること")
  void index_returns_view_with_model_attributes() throws Exception {
    given(userUseCase.findAll())
        .willReturn(
            List.of(
                new UserListItem(
                    1L, "Alice", "alice@example.com", 1L, "開発部", 1L, "部長", "ADMIN", true, NOW)));
    given(departmentUseCase.findAll()).willReturn(List.of(new DepartmentDto(1L, "開発部", null, 1)));
    given(positionUseCase.findAll()).willReturn(List.of(new PositionDto(1L, "部長", 6, NOW)));

    mockMvc
        .perform(get("/users"))
        .andExpect(status().isOk())
        .andExpect(view().name("users"))
        .andExpect(model().attributeExists("users"))
        .andExpect(model().attributeExists("departments"))
        .andExpect(model().attributeExists("positions"));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  @DisplayName("ユーザーを作成して成功フラッシュ付きでリダイレクトされること")
  void create_redirects_with_success() throws Exception {
    given(userUseCase.create("Alice", "alice@example.com", "password123", null, null, "USER"))
        .willReturn(
            new User(1L, "Alice", "alice@example.com", "hash", null, null, "USER", true, NOW, NOW));

    mockMvc
        .perform(
            post("/users")
                .with(csrf())
                .param("name", "Alice")
                .param("email", "alice@example.com")
                .param("password", "password123")
                .param("role", "USER"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/users"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  @DisplayName("バリデーションエラー時にエラーフラッシュ付きでリダイレクトされること")
  void create_with_validation_errors_redirects_with_error() throws Exception {
    mockMvc
        .perform(
            post("/users")
                .with(csrf())
                .param("name", "")
                .param("email", "invalid")
                .param("password", "short")
                .param("role", ""))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/users"))
        .andExpect(flash().attributeExists("error"));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  @DisplayName("ユーザーを更新してリダイレクトされること")
  void update_redirects_with_success() throws Exception {
    given(userUseCase.update(1L, "Bob", "bob@example.com", 1L, 1L, "ADMIN"))
        .willReturn(
            new User(1L, "Bob", "bob@example.com", "hash", 1L, 1L, "ADMIN", true, NOW, NOW));

    mockMvc
        .perform(
            post("/users/1/edit")
                .with(csrf())
                .param("name", "Bob")
                .param("email", "bob@example.com")
                .param("departmentId", "1")
                .param("positionId", "1")
                .param("role", "ADMIN"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/users"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  @DisplayName("パスワードリセットしてリダイレクトされること")
  void resetPassword_redirects_with_success() throws Exception {
    mockMvc
        .perform(post("/users/1/password").with(csrf()).param("password", "newpassword123"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/users"))
        .andExpect(flash().attributeExists("success"));

    then(userUseCase).should().resetPassword(1L, "newpassword123");
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  @DisplayName("有効/無効を切り替えてリダイレクトされること")
  void toggleEnabled_redirects_with_success() throws Exception {
    mockMvc
        .perform(post("/users/1/toggle-enabled").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/users"))
        .andExpect(flash().attributeExists("success"));

    then(userUseCase).should().toggleEnabled(1L);
  }

  @Test
  @WithMockUser
  @DisplayName("ADMIN以外のユーザーはアクセスが拒否されること")
  void non_admin_user_is_forbidden() throws Exception {
    mockMvc.perform(get("/users")).andExpect(status().isForbidden());
  }
}
