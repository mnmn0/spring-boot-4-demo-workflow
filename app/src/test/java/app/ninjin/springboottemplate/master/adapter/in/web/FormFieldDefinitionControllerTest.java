package app.ninjin.springboottemplate.master.adapter.in.web;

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

import app.ninjin.springboottemplate.master.application.port.in.FormFieldDefinitionUseCase;
import app.ninjin.springboottemplate.master.application.port.in.FormFieldDefinitionUseCase.FormFieldIndexData;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException;
import app.ninjin.springboottemplate.master.domain.FormFieldNameAlreadyExistsException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(FormFieldDefinitionController.class)
class FormFieldDefinitionControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean FormFieldDefinitionUseCase formFieldDefinitionUseCase;
  @MockitoBean OptionsJsonParser optionsJsonParser;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private ApplicationType appType() {
    return new ApplicationType(5L, "経費精算", "経費の精算申請", true, NOW, NOW);
  }

  private FormFieldDefinition field(Long id, String fieldName) {
    return new FormFieldDefinition(
        id, 5L, 0, fieldName, fieldName, FieldType.TEXT, false, List.of(), false, false, NOW, NOW);
  }

  @Test
  @WithMockUser
  @DisplayName("フォームフィールド一覧ページが表示されること")
  void index_returns_view() throws Exception {
    var data = new FormFieldIndexData(appType(), List.of(field(1L, "amount")), Map.of());
    given(formFieldDefinitionUseCase.loadIndexData(5L)).willReturn(data);

    mockMvc
        .perform(get("/application-types/5/form-fields"))
        .andExpect(status().isOk())
        .andExpect(view().name("form-field-definitions"))
        .andExpect(model().attributeExists("applicationType"))
        .andExpect(model().attributeExists("formFields"))
        .andExpect(model().attributeExists("fieldTypes"));
  }

  @Test
  @WithMockUser
  @DisplayName("フォームフィールドを作成してリダイレクトされること")
  void create_redirects() throws Exception {
    given(optionsJsonParser.parse(any())).willReturn(List.of());
    given(
            formFieldDefinitionUseCase.create(
                eq(5L), eq("amount"), eq("金額"), eq(FieldType.NUMBER), eq(true), any(), eq(false)))
        .willReturn(
            new FormFieldDefinition(
                1L,
                5L,
                0,
                "amount",
                "金額",
                FieldType.NUMBER,
                true,
                List.of(),
                false,
                false,
                NOW,
                NOW));

    mockMvc
        .perform(
            post("/application-types/5/form-fields")
                .with(csrf())
                .param("fieldName", "amount")
                .param("label", "金額")
                .param("fieldType", "NUMBER")
                .param("required", "true")
                .param("usedForCondition", "false"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types/5/form-fields"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @WithMockUser
  @DisplayName("バリデーションエラーの場合、エラーメッセージ付きでリダイレクトされること")
  void create_with_validation_error_redirects_with_error() throws Exception {
    mockMvc
        .perform(
            post("/application-types/5/form-fields")
                .with(csrf())
                .param("fieldName", "")
                .param("label", "")
                .param("fieldType", "TEXT"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types/5/form-fields"))
        .andExpect(flash().attributeExists("error"));
  }

  @Test
  @WithMockUser
  @DisplayName("同名のフィールドが存在する場合、作成時にエラーメッセージ付きでリダイレクトされること")
  void create_with_duplicate_name_redirects_with_error() throws Exception {
    given(optionsJsonParser.parse(any())).willReturn(List.of());
    given(
            formFieldDefinitionUseCase.create(
                eq(5L), eq("amount"), eq("金額"), eq(FieldType.NUMBER), eq(false), any(), eq(false)))
        .willThrow(new FormFieldNameAlreadyExistsException("amount"));

    mockMvc
        .perform(
            post("/application-types/5/form-fields")
                .with(csrf())
                .param("fieldName", "amount")
                .param("label", "金額")
                .param("fieldType", "NUMBER"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types/5/form-fields"))
        .andExpect(flash().attributeExists("error"));
  }

  @Test
  @WithMockUser
  @DisplayName("フォームフィールドを更新してリダイレクトされること")
  void update_redirects() throws Exception {
    given(optionsJsonParser.parse(any())).willReturn(List.of());
    given(
            formFieldDefinitionUseCase.update(
                eq(1L),
                eq("new_name"),
                eq("新ラベル"),
                eq(FieldType.TEXTAREA),
                eq(false),
                any(),
                eq(false)))
        .willReturn(
            new FormFieldDefinition(
                1L,
                5L,
                0,
                "new_name",
                "新ラベル",
                FieldType.TEXTAREA,
                false,
                List.of(),
                false,
                false,
                NOW,
                NOW));

    mockMvc
        .perform(
            post("/application-types/5/form-fields/1/edit")
                .with(csrf())
                .param("fieldName", "new_name")
                .param("label", "新ラベル")
                .param("fieldType", "TEXTAREA")
                .param("required", "false")
                .param("usedForCondition", "false"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types/5/form-fields"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @WithMockUser
  @DisplayName("存在しないフィールドを更新するとエラーメッセージ付きでリダイレクトされること")
  void update_not_found_redirects_with_error() throws Exception {
    given(optionsJsonParser.parse(any())).willReturn(List.of());
    given(
            formFieldDefinitionUseCase.update(
                eq(99L), eq("name"), eq("ラベル"), eq(FieldType.TEXT), eq(false), any(), eq(false)))
        .willThrow(new FormFieldDefinitionNotFoundException(99L));

    mockMvc
        .perform(
            post("/application-types/5/form-fields/99/edit")
                .with(csrf())
                .param("fieldName", "name")
                .param("label", "ラベル")
                .param("fieldType", "TEXT"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types/5/form-fields"))
        .andExpect(flash().attributeExists("error"));
  }

  @Test
  @WithMockUser
  @DisplayName("フォームフィールドを削除してリダイレクトされること")
  void delete_redirects() throws Exception {
    mockMvc
        .perform(post("/application-types/5/form-fields/1/delete").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types/5/form-fields"))
        .andExpect(flash().attributeExists("success"));

    then(formFieldDefinitionUseCase).should().delete(1L);
  }

  @Test
  @WithMockUser
  @DisplayName("存在しないフィールドを削除するとエラーメッセージ付きでリダイレクトされること")
  void delete_not_found_redirects_with_error() throws Exception {
    org.mockito.Mockito.doThrow(new FormFieldDefinitionNotFoundException(99L))
        .when(formFieldDefinitionUseCase)
        .delete(99L);

    mockMvc
        .perform(post("/application-types/5/form-fields/99/delete").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types/5/form-fields"))
        .andExpect(flash().attributeExists("error"));
  }
}
