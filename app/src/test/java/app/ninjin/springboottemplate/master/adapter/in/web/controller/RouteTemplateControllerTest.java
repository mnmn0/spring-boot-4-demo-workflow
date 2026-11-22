package app.ninjin.springboottemplate.master.adapter.in.web.controller;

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

import app.ninjin.springboottemplate.master.application.port.in.RouteTemplateUseCase;
import app.ninjin.springboottemplate.master.application.port.in.dto.applicationtype.ApplicationTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.ApprovalTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.RouteTemplateDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.RouteTemplateIndexDataDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.RouteTemplateStepDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.StepTypeDto;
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

@WebMvcTest(RouteTemplateController.class)
@WithMockUser
class RouteTemplateControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean RouteTemplateUseCase routeTemplateUseCase;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  @DisplayName("ルートテンプレート未作成時にページが表示されること")
  void index_shows_create_button_when_no_template() throws Exception {
    var applicationType = new ApplicationTypeDto(1L, "経費精算", null, true, NOW, NOW);
    var data =
        new RouteTemplateIndexDataDto(
            applicationType,
            null,
            List.of(),
            List.of(),
            Map.of(),
            Map.of(),
            Map.of(),
            List.of(),
            List.of());
    given(routeTemplateUseCase.loadIndexData(1L)).willReturn(data);

    mockMvc
        .perform(get("/application-types/1/route-template"))
        .andExpect(status().isOk())
        .andExpect(view().name("route-template"))
        .andExpect(model().attribute("routeTemplate", (Object) null));
  }

  @Test
  @DisplayName("ルートテンプレート作成済み時にステップ一覧が表示されること")
  void index_shows_steps_when_template_exists() throws Exception {
    var applicationType = new ApplicationTypeDto(1L, "経費精算", null, true, NOW, NOW);
    var template = new RouteTemplateDto(1L, 1L, NOW, NOW);
    var step =
        new RouteTemplateStepDto(
            10L,
            1L,
            0,
            StepTypeDto.APPLICANT_MANAGER,
            ApprovalTypeDto.APPROVE,
            null,
            null,
            null,
            NOW,
            NOW);
    var data =
        new RouteTemplateIndexDataDto(
            applicationType,
            template,
            List.of(step),
            List.of(),
            Map.of(),
            Map.of(),
            Map.of(),
            List.of(),
            List.of());
    given(routeTemplateUseCase.loadIndexData(1L)).willReturn(data);

    mockMvc
        .perform(get("/application-types/1/route-template"))
        .andExpect(status().isOk())
        .andExpect(view().name("route-template"))
        .andExpect(model().attributeExists("routeTemplate", "steps"));
  }

  @Test
  @DisplayName("ルートテンプレートを作成してリダイレクトされること")
  void create_redirects_with_success() throws Exception {
    given(routeTemplateUseCase.create(1L)).willReturn(new RouteTemplateDto(1L, 1L, NOW, NOW));

    mockMvc
        .perform(post("/application-types/1/route-template").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types/1/route-template"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @DisplayName("ステップを追加してリダイレクトされること")
  void addStep_redirects_with_success() throws Exception {
    var step =
        new RouteTemplateStepDto(
            10L,
            1L,
            0,
            StepTypeDto.APPLICANT_MANAGER,
            ApprovalTypeDto.APPROVE,
            null,
            null,
            null,
            NOW,
            NOW);
    given(
            routeTemplateUseCase.addStep(
                1L, StepTypeDto.APPLICANT_MANAGER, ApprovalTypeDto.APPROVE, null, null, null))
        .willReturn(step);

    mockMvc
        .perform(
            post("/application-types/1/route-template/steps")
                .with(csrf())
                .param("stepType", "APPLICANT_MANAGER")
                .param("approvalType", "APPROVE"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types/1/route-template"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @DisplayName("ステップを更新してリダイレクトされること")
  void updateStep_redirects_with_success() throws Exception {
    var step =
        new RouteTemplateStepDto(
            10L,
            1L,
            0,
            StepTypeDto.DEPARTMENT_MANAGER,
            ApprovalTypeDto.CIRCULATION,
            null,
            null,
            null,
            NOW,
            NOW);
    given(
            routeTemplateUseCase.updateStep(
                1L,
                10L,
                StepTypeDto.DEPARTMENT_MANAGER,
                ApprovalTypeDto.CIRCULATION,
                null,
                null,
                null))
        .willReturn(step);

    mockMvc
        .perform(
            post("/application-types/1/route-template/steps/10/edit")
                .with(csrf())
                .param("stepType", "DEPARTMENT_MANAGER")
                .param("approvalType", "CIRCULATION"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types/1/route-template"))
        .andExpect(flash().attributeExists("success"));
  }

  @Test
  @DisplayName("ステップを削除してリダイレクトされること")
  void deleteStep_redirects_with_success() throws Exception {
    mockMvc
        .perform(post("/application-types/1/route-template/steps/10/delete").with(csrf()))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/application-types/1/route-template"))
        .andExpect(flash().attributeExists("success"));

    then(routeTemplateUseCase).should().deleteStep(10L);
  }
}
