package app.ninjin.springboottemplate.application.adapter.in.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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

import app.ninjin.springboottemplate.application.application.port.in.ApplicationCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationDetailDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationPageDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.forms.EditFormDataDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.forms.NewFormDataDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.shared.ApplicationTypeReferenceDto;
import app.ninjin.springboottemplate.application.application.presenter.ApplicationDetailPresenter;
import app.ninjin.springboottemplate.application.application.presenter.ApplicationDetailPresenter.ApplicationDetailView;
import app.ninjin.springboottemplate.application.domain.NotApplicationOwnerException;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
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

@WebMvcTest(ApplicationController.class)
@WithMockUser
class ApplicationControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean ApplicationCommandUseCase applicationCommandUseCase;
  @MockitoBean ApplicationQueryUseCase applicationQueryUseCase;
  @MockitoBean ApplicationDetailPresenter applicationDetailPresenter;
  @MockitoBean AuthenticatedUserHolder authenticatedUserHolder;

  private static final Long TEST_USER_ID = 1L;
  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @BeforeEach
  void setUp() {
    given(authenticatedUserHolder.getCurrentUserId()).willReturn(TEST_USER_ID);
  }

  @Test
  @DisplayName("申請一覧ページが表示されること")
  void list_returns_view_with_page_data() throws Exception {
    var page = new ApplicationPageDto(List.of(), 0L, 1, 0);
    given(
            applicationQueryUseCase.listByApplicant(
                eq(TEST_USER_ID), any(), any(), any(), any(), eq(1)))
        .willReturn(page);
    given(applicationQueryUseCase.listApplicationTypes()).willReturn(List.of());

    mockMvc
        .perform(get("/applications"))
        .andExpect(status().isOk())
        .andExpect(view().name("applications/list"))
        .andExpect(model().attributeExists("page", "applicationTypes"))
        .andExpect(model().attribute("activeMenu", "applications"));
  }

  @Test
  @DisplayName("新規申請フォームが表示されること")
  void newForm_returns_view_with_form_data() throws Exception {
    var types = List.of(new ApplicationTypeReferenceDto(1L, "経費精算", null, true));
    var data = new NewFormDataDto(types, List.of(), 1L);
    given(applicationQueryUseCase.getNewFormData(1L)).willReturn(data);

    mockMvc
        .perform(get("/applications/new").param("applicationTypeId", "1"))
        .andExpect(status().isOk())
        .andExpect(view().name("applications/new"))
        .andExpect(model().attributeExists("applicationTypes", "formFields", "selectedTypeId"))
        .andExpect(model().attribute("activeMenu", "applications"));
  }

  @Test
  @DisplayName("申請を作成して編集画面にリダイレクトされること")
  void create_redirects_on_success() throws Exception {
    var app =
        new ApplicationDto(10L, 1L, TEST_USER_ID, "テスト申請", ApplicationStatusDto.DRAFT, NOW, NOW);
    given(applicationCommandUseCase.create(eq(1L), eq(TEST_USER_ID), eq("テスト申請"), any()))
        .willReturn(app);

    mockMvc
        .perform(
            post("/applications")
                .with(csrf())
                .param("applicationTypeId", "1")
                .param("title", "テスト申請"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications/10/edit"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @DisplayName("編集フォームが表示されること")
  void editForm_returns_view_with_edit_data() throws Exception {
    var app =
        new ApplicationDto(10L, 1L, TEST_USER_ID, "テスト申請", ApplicationStatusDto.DRAFT, NOW, NOW);
    var editData = new EditFormDataDto(app, "経費精算", List.of(), Map.of());
    given(applicationQueryUseCase.getEditFormData(10L, TEST_USER_ID)).willReturn(editData);

    mockMvc
        .perform(get("/applications/10/edit"))
        .andExpect(status().isOk())
        .andExpect(view().name("applications/edit"))
        .andExpect(model().attributeExists("currentApplication", "formFields", "formValues"))
        .andExpect(model().attribute("activeMenu", "applications"));
  }

  @Test
  @DisplayName("申請詳細ページが表示されること")
  void detail_returns_view_with_detail_data() throws Exception {
    var app =
        new ApplicationDto(10L, 1L, TEST_USER_ID, "テスト申請", ApplicationStatusDto.DRAFT, NOW, NOW);
    var detail =
        new ApplicationDetailDto(
            app, "経費精算", "テストユーザー", List.of(), null, List.of(), Map.of(), List.of());
    given(applicationQueryUseCase.findDetailById(10L)).willReturn(detail);
    var detailView = new ApplicationDetailView(detail, false, false, null, -1);
    given(applicationDetailPresenter.toView(detail)).willReturn(detailView);

    mockMvc
        .perform(get("/applications/10"))
        .andExpect(status().isOk())
        .andExpect(view().name("applications/detail"))
        .andExpect(model().attributeExists("view"))
        .andExpect(model().attribute("activeMenu", "applications"));
  }

  @Test
  @DisplayName("申請を提出してリダイレクトされること")
  void submit_redirects_on_success() throws Exception {
    mockMvc
        .perform(post("/applications/10/submit").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications/10"))
        .andExpect(flash().attributeExists("success"));

    then(applicationCommandUseCase).should().submit(10L, TEST_USER_ID);
  }

  @Test
  @DisplayName("下書き保存して編集画面にリダイレクトされること")
  void saveDraft_redirects_on_success() throws Exception {
    mockMvc
        .perform(post("/applications/10/save-draft").with(csrf()).param("title", "更新タイトル"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications/10/edit"))
        .andExpect(flash().attributeExists("success"));

    then(applicationCommandUseCase)
        .should()
        .saveDraft(eq(10L), eq(TEST_USER_ID), eq("更新タイトル"), any());
  }

  @Test
  @DisplayName("他のユーザーの申請を下書き保存しようとすると一覧にリダイレクトされること")
  void saveDraft_redirects_when_not_owner() throws Exception {
    willThrow(new NotApplicationOwnerException(10L, TEST_USER_ID))
        .given(applicationCommandUseCase)
        .saveDraft(eq(10L), eq(TEST_USER_ID), any(), any());

    mockMvc
        .perform(post("/applications/10/save-draft").with(csrf()).param("title", "更新タイトル"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications"))
        .andExpect(flash().attributeExists("error"));
  }

  @Test
  @DisplayName("他のユーザーの申請を提出しようとすると一覧にリダイレクトされること")
  void submit_redirects_when_not_owner() throws Exception {
    willThrow(new NotApplicationOwnerException(10L, TEST_USER_ID))
        .given(applicationCommandUseCase)
        .submit(10L, TEST_USER_ID);

    mockMvc
        .perform(post("/applications/10/submit").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications"))
        .andExpect(flash().attributeExists("error"));
  }

  @Test
  @DisplayName("他のユーザーの申請を編集しようとすると一覧にリダイレクトされること")
  void editForm_redirects_when_not_owner() throws Exception {
    given(applicationQueryUseCase.getEditFormData(10L, TEST_USER_ID))
        .willThrow(new NotApplicationOwnerException(10L, TEST_USER_ID));

    mockMvc
        .perform(get("/applications/10/edit"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications"));
  }

  @Test
  @DisplayName("DRAFT/SENT_BACK以外の申請を編集しようとすると詳細にリダイレクトされること")
  void editForm_redirects_when_not_editable_status() throws Exception {
    var app =
        new ApplicationDto(
            10L, 1L, TEST_USER_ID, "テスト申請", ApplicationStatusDto.IN_PROGRESS, NOW, NOW);
    var editData = new EditFormDataDto(app, "経費精算", List.of(), Map.of());
    given(applicationQueryUseCase.getEditFormData(10L, TEST_USER_ID)).willReturn(editData);

    mockMvc
        .perform(get("/applications/10/edit"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/applications/10"));
  }
}
