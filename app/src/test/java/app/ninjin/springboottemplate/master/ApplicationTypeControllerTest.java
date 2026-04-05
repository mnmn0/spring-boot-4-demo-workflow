package app.ninjin.springboottemplate.master;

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

import app.ninjin.springboottemplate.master.adapter.in.web.ApplicationTypeController;
import app.ninjin.springboottemplate.master.application.port.in.ApplicationTypeUseCase;
import app.ninjin.springboottemplate.master.application.port.in.dto.ApplicationTypeDto;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNameAlreadyExistsException;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ApplicationTypeController.class)
class ApplicationTypeControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean ApplicationTypeUseCase applicationTypeUseCase;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  @WithMockUser
  @DisplayName("申請種別一覧ページが表示されること")
  void index_returns_view() throws Exception {
    given(applicationTypeUseCase.findAll())
        .willReturn(List.of(new ApplicationTypeDto(1L, "経費精算", "経費の精算申請", true, NOW, NOW)));

    mockMvc
        .perform(get("/application-types"))
        .andExpect(status().isOk())
        .andExpect(view().name("application-types"))
        .andExpect(model().attributeExists("applicationTypes"));
  }

  @Test
  @WithMockUser
  @DisplayName("申請種別を作成してリダイレクトされること")
  void create_redirects() throws Exception {
    given(applicationTypeUseCase.create("経費精算", "経費の精算申請"))
        .willReturn(new ApplicationTypeDto(1L, "経費精算", "経費の精算申請", true, NOW, NOW));

    mockMvc
        .perform(
            post("/application-types")
                .with(csrf())
                .param("name", "経費精算")
                .param("description", "経費の精算申請"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @WithMockUser
  @DisplayName("バリデーションエラーの場合、エラーメッセージ付きでリダイレクトされること")
  void create_with_validation_error_redirects_with_error() throws Exception {
    mockMvc
        .perform(post("/application-types").with(csrf()).param("name", ""))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types"))
        .andExpect(flash().attributeExists("error"));
  }

  @Test
  @WithMockUser
  @DisplayName("同名の申請種別が存在する場合、作成時にエラーメッセージ付きでリダイレクトされること")
  void create_with_duplicate_name_redirects_with_error() throws Exception {
    given(applicationTypeUseCase.create("経費精算", null))
        .willThrow(new ApplicationTypeNameAlreadyExistsException("経費精算"));

    mockMvc
        .perform(post("/application-types").with(csrf()).param("name", "経費精算"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types"))
        .andExpect(flash().attributeExists("error"));
  }

  @Test
  @WithMockUser
  @DisplayName("申請種別を更新してリダイレクトされること")
  void update_redirects() throws Exception {
    given(applicationTypeUseCase.update(1L, "稟議", "稟議申請"))
        .willReturn(new ApplicationTypeDto(1L, "稟議", "稟議申請", true, NOW, NOW));

    mockMvc
        .perform(
            post("/application-types/1/edit")
                .with(csrf())
                .param("name", "稟議")
                .param("description", "稟議申請"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @WithMockUser
  @DisplayName("存在しない申請種別を更新するとエラーメッセージ付きでリダイレクトされること")
  void update_not_found_redirects_with_error() throws Exception {
    given(applicationTypeUseCase.update(99L, "稟議", "稟議申請"))
        .willThrow(new ApplicationTypeNotFoundException(99L));

    mockMvc
        .perform(
            post("/application-types/99/edit")
                .with(csrf())
                .param("name", "稟議")
                .param("description", "稟議申請"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types"))
        .andExpect(flash().attributeExists("error"));
  }

  @Test
  @WithMockUser
  @DisplayName("申請種別の有効/無効を切り替えてリダイレクトされること")
  void toggle_enabled_redirects() throws Exception {
    given(applicationTypeUseCase.toggleEnabled(1L))
        .willReturn(new ApplicationTypeDto(1L, "経費精算", "経費の精算申請", false, NOW, NOW));

    mockMvc
        .perform(post("/application-types/1/toggle-enabled").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types"))
        .andExpect(flash().attributeExists("success"));

    then(applicationTypeUseCase).should().toggleEnabled(1L);
  }

  @Test
  @WithMockUser
  @DisplayName("存在しない申請種別の有効/無効切り替えでエラーメッセージ付きリダイレクトされること")
  void toggle_enabled_not_found_redirects_with_error() throws Exception {
    given(applicationTypeUseCase.toggleEnabled(99L))
        .willThrow(new ApplicationTypeNotFoundException(99L));

    mockMvc
        .perform(post("/application-types/99/toggle-enabled").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types"))
        .andExpect(flash().attributeExists("error"));
  }
}
