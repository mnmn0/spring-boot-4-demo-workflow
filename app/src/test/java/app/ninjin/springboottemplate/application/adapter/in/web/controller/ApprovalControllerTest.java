package app.ninjin.springboottemplate.application.adapter.in.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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

import app.ninjin.springboottemplate.application.application.port.in.ApplicationCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalPageDto;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ApprovalController.class)
@WithMockUser
class ApprovalControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean ApplicationCommandUseCase applicationCommandUseCase;
  @MockitoBean ApplicationQueryUseCase applicationQueryUseCase;
  @MockitoBean ApprovalCommandUseCase approvalCommandUseCase;
  @MockitoBean ApprovalQueryUseCase approvalQueryUseCase;
  @MockitoBean AuthenticatedUserHolder authenticatedUserHolder;

  private static final Long TEST_USER_ID = 1L;

  @BeforeEach
  void setUp() {
    given(authenticatedUserHolder.getCurrentUserId()).willReturn(TEST_USER_ID);
  }

  @Test
  @DisplayName("承認待ち一覧ページが表示されること")
  void pendingList_returns_view_with_page_data() throws Exception {
    var page = new PendingApprovalPageDto(List.of(), 0L, 1, 0);
    given(approvalQueryUseCase.listPendingApprovals(eq(TEST_USER_ID), any(), any(), eq(1)))
        .willReturn(page);
    given(applicationQueryUseCase.listApplicationTypes()).willReturn(List.of());

    mockMvc
        .perform(get("/approvals"))
        .andExpect(status().isOk())
        .andExpect(view().name("approvals/list"))
        .andExpect(model().attributeExists("page", "applicationTypes"))
        .andExpect(model().attribute("activeMenu", "approvals"));
  }

  @Test
  @DisplayName("承認してリダイレクトされること")
  void approve_redirects_on_success() throws Exception {
    mockMvc
        .perform(post("/applications/10/approve").with(csrf()).param("comment", "承認します"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications/10"))
        .andExpect(flash().attributeExists("success"));

    then(approvalCommandUseCase).should().approve(10L, TEST_USER_ID, null, "承認します");
  }

  @Test
  @DisplayName("却下してリダイレクトされること")
  void reject_redirects_on_success() throws Exception {
    mockMvc
        .perform(post("/applications/10/reject").with(csrf()).param("comment", "却下します"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications/10"))
        .andExpect(flash().attributeExists("success"));

    then(approvalCommandUseCase).should().reject(10L, TEST_USER_ID, null, "却下します");
  }

  @Test
  @DisplayName("却下時にコメントが空の場合、エラーメッセージ付きでリダイレクトされること")
  void reject_with_empty_comment_redirects_with_error() throws Exception {
    mockMvc
        .perform(post("/applications/10/reject").with(csrf()).param("comment", ""))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications/10"))
        .andExpect(flash().attributeExists("error"));
  }

  @Test
  @DisplayName("差し戻してリダイレクトされること")
  void sendBack_redirects_on_success() throws Exception {
    mockMvc
        .perform(
            post("/applications/10/send-back")
                .with(csrf())
                .param("sendBackToStepOrder", "0")
                .param("comment", "修正してください"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications/10"))
        .andExpect(flash().attributeExists("success"));

    then(approvalCommandUseCase).should().sendBack(10L, TEST_USER_ID, null, 0, "修正してください");
  }

  @Test
  @DisplayName("再申請してリダイレクトされること")
  void resubmit_redirects_on_success() throws Exception {
    mockMvc
        .perform(post("/applications/10/resubmit").with(csrf()).param("title", "修正タイトル"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications/10"))
        .andExpect(flash().attributeExists("success"));

    then(applicationCommandUseCase)
        .should()
        .resubmit(eq(10L), eq(TEST_USER_ID), eq("修正タイトル"), any());
  }

  @Test
  @DisplayName("回覧確認してリダイレクトされること")
  void circulate_redirects_on_success() throws Exception {
    mockMvc
        .perform(post("/applications/10/circulate").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications/10"))
        .andExpect(flash().attributeExists("success"));

    then(approvalCommandUseCase).should().circulate(10L, TEST_USER_ID, null);
  }

  @Test
  @DisplayName("回覧待ち一覧ページが表示されること")
  void circulationList_returns_view_with_page_data() throws Exception {
    var page = new PendingApprovalPageDto(List.of(), 0L, 1, 0);
    given(approvalQueryUseCase.listPendingCirculations(TEST_USER_ID, 1)).willReturn(page);

    mockMvc
        .perform(get("/circulations"))
        .andExpect(status().isOk())
        .andExpect(view().name("circulations/list"))
        .andExpect(model().attributeExists("page"))
        .andExpect(model().attribute("activeMenu", "circulations"));
  }
}
