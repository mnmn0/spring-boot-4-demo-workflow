package app.ninjin.springboottemplate.organization;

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

import app.ninjin.springboottemplate.organization.adapter.in.web.PositionController;
import app.ninjin.springboottemplate.organization.application.port.in.PositionUseCase;
import app.ninjin.springboottemplate.organization.application.port.in.dto.PositionDto;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PositionController.class)
class PositionControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean PositionUseCase positionUseCase;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  @WithMockUser
  @DisplayName("役職一覧ページが表示されること")
  void index_returns_view() throws Exception {
    given(positionUseCase.findAll()).willReturn(List.of(new PositionDto(1L, "部長", 6, NOW)));

    mockMvc
        .perform(get("/positions"))
        .andExpect(status().isOk())
        .andExpect(view().name("positions"))
        .andExpect(model().attributeExists("positions"));
  }

  @Test
  @WithMockUser
  @DisplayName("役職を作成してリダイレクトされること")
  void create_redirects() throws Exception {
    given(positionUseCase.create("課長", 4)).willReturn(new PositionDto(1L, "課長", 4, NOW));

    mockMvc
        .perform(post("/positions").with(csrf()).param("name", "課長").param("level", "4"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/positions"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @WithMockUser
  @DisplayName("役職を更新してリダイレクトされること")
  void update_redirects() throws Exception {
    given(positionUseCase.update(1L, "新名", 5)).willReturn(new PositionDto(1L, "新名", 5, NOW));

    mockMvc
        .perform(post("/positions/1/edit").with(csrf()).param("name", "新名").param("level", "5"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/positions"));
  }

  @Test
  @WithMockUser
  @DisplayName("役職を削除してリダイレクトされること")
  void delete_redirects() throws Exception {
    mockMvc
        .perform(post("/positions/1/delete").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/positions"))
        .andExpect(flash().attributeExists("success"));

    then(positionUseCase).should().delete(1L);
  }
}
