package app.ninjin.springboottemplate.application.adapter.in.web.controller;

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

import app.ninjin.springboottemplate.application.application.port.in.ProxyApprovalCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ProxyApprovalQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalListDataDto;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProxyApprovalController.class)
@WithMockUser
class ProxyApprovalControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean ProxyApprovalCommandUseCase proxyApprovalCommandUseCase;
  @MockitoBean ProxyApprovalQueryUseCase proxyApprovalQueryUseCase;
  @MockitoBean AuthenticatedUserHolder authenticatedUserHolder;

  private static final Long TEST_USER_ID = 1L;
  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @BeforeEach
  void setUp() {
    given(authenticatedUserHolder.getCurrentUserId()).willReturn(TEST_USER_ID);
  }

  @Test
  @DisplayName("代理承認設定一覧ページが表示されること")
  void list_returns_view_with_list_data() throws Exception {
    var data = new ProxyApprovalListDataDto(List.of(), Map.of(), TEST_USER_ID, List.of());
    given(proxyApprovalQueryUseCase.loadListData(TEST_USER_ID)).willReturn(data);

    mockMvc
        .perform(get("/proxy-approvals"))
        .andExpect(status().isOk())
        .andExpect(view().name("proxy-approvals/list"))
        .andExpect(model().attributeExists("proxyApprovals", "userNames", "currentUserId", "users"))
        .andExpect(model().attribute("activeMenu", "proxyApprovals"));
  }

  @Test
  @DisplayName("代理承認設定を作成してリダイレクトされること")
  void create_redirects_on_success() throws Exception {
    var proxy =
        new ProxyApprovalDto(
            1L, TEST_USER_ID, 2L, LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30), NOW, NOW);
    given(
            proxyApprovalCommandUseCase.create(
                TEST_USER_ID, 2L, LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30)))
        .willReturn(proxy);

    mockMvc
        .perform(
            post("/proxy-approvals")
                .with(csrf())
                .param("originalUserId", "1")
                .param("proxyUserId", "2")
                .param("startDate", "2026-04-01")
                .param("endDate", "2026-04-30"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/proxy-approvals"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @DisplayName("代理承認設定を更新してリダイレクトされること")
  void update_redirects_on_success() throws Exception {
    mockMvc
        .perform(
            post("/proxy-approvals/1/update")
                .with(csrf())
                .param("proxyUserId", "3")
                .param("startDate", "2026-05-01")
                .param("endDate", "2026-05-31"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/proxy-approvals"))
        .andExpect(flash().attributeExists("success"));

    then(proxyApprovalCommandUseCase)
        .should()
        .update(1L, 3L, LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 31));
  }

  @Test
  @DisplayName("代理承認設定を削除してリダイレクトされること")
  void delete_redirects_on_success() throws Exception {
    mockMvc
        .perform(post("/proxy-approvals/1/delete").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/proxy-approvals"))
        .andExpect(flash().attributeExists("success"));

    then(proxyApprovalCommandUseCase).should().delete(1L);
  }

  @Test
  @DisplayName("バリデーションエラーの場合、エラーメッセージ付きでリダイレクトされること")
  void create_with_validation_error_redirects_with_error() throws Exception {
    mockMvc
        .perform(
            post("/proxy-approvals")
                .with(csrf())
                .param("originalUserId", "")
                .param("proxyUserId", "")
                .param("startDate", "")
                .param("endDate", ""))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/proxy-approvals"))
        .andExpect(flash().attributeExists("error"));
  }
}
