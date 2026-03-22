package app.ninjin.springboottemplate.organization;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import app.ninjin.springboottemplate.organization.adapter.in.web.DepartmentController;
import app.ninjin.springboottemplate.organization.application.port.in.DepartmentTreeNode;
import app.ninjin.springboottemplate.organization.application.port.in.DepartmentUseCase;
import app.ninjin.springboottemplate.organization.domain.Department;
import app.ninjin.springboottemplate.organization.domain.HasChildDepartmentsException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DepartmentController.class)
class DepartmentControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean DepartmentUseCase departmentUseCase;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  @WithMockUser
  @DisplayName("部署一覧ページが表示されること")
  void index_returns_view() throws Exception {
    var tree = List.of(new DepartmentTreeNode(1L, "本社", 1, List.of()));
    given(departmentUseCase.getTree()).willReturn(tree);
    given(departmentUseCase.findAll())
        .willReturn(List.of(new Department(1L, "本社", null, "/1/", NOW, NOW)));

    mockMvc
        .perform(get("/departments"))
        .andExpect(status().isOk())
        .andExpect(view().name("departments"))
        .andExpect(model().attributeExists("departments", "allDepartments"));
  }

  @Test
  @WithMockUser
  @DisplayName("部署を作成してリダイレクトされること")
  void create_redirects() throws Exception {
    given(departmentUseCase.create("営業部", null))
        .willReturn(new Department(2L, "営業部", null, "/2/", NOW, NOW));

    mockMvc
        .perform(post("/departments").with(csrf()).param("name", "営業部"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/departments"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @WithMockUser
  @DisplayName("部署名を更新してリダイレクトされること")
  void update_redirects() throws Exception {
    var existing = new Department(1L, "旧名", null, "/1/", NOW, NOW);
    given(departmentUseCase.findById(1L)).willReturn(Optional.of(existing));
    given(departmentUseCase.update(1L, "新名", null))
        .willReturn(new Department(1L, "新名", null, "/1/", NOW, NOW));

    mockMvc
        .perform(post("/departments/1/edit").with(csrf()).param("name", "新名"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/departments"));
  }

  @Test
  @WithMockUser
  @DisplayName("部署を削除してリダイレクトされること")
  void delete_redirects() throws Exception {
    mockMvc
        .perform(post("/departments/1/delete").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/departments"))
        .andExpect(flash().attributeExists("success"));

    then(departmentUseCase).should().delete(1L);
  }

  @Test
  @WithMockUser
  @DisplayName("子部署がある場合、エラーメッセージが表示されること")
  void delete_shows_error_when_has_children() throws Exception {
    willThrow(new HasChildDepartmentsException(1L)).given(departmentUseCase).delete(1L);

    mockMvc
        .perform(post("/departments/1/delete").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/departments"))
        .andExpect(flash().attributeExists("error"));
  }
}
