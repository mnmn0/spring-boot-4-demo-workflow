package app.ninjin.springboottemplate.application.adapter.in.web.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import app.ninjin.springboottemplate.application.application.port.in.DashboardQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.dashboard.DashboardSummaryDto;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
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

@WebMvcTest(DashboardController.class)
@WithMockUser
class DashboardControllerTest {

  @Autowired MockMvc mockMvc;

  @MockitoBean DashboardQueryUseCase dashboardQueryUseCase;
  @MockitoBean AuthenticatedUserHolder authenticatedUserHolder;

  private static final Long TEST_USER_ID = 1L;

  @BeforeEach
  void setUp() {
    given(authenticatedUserHolder.getCurrentUserId()).willReturn(TEST_USER_ID);
  }

  @Test
  @DisplayName("ダッシュボードページが表示されること")
  void dashboard_returns_view_with_summary() throws Exception {
    var summary =
        new DashboardSummaryDto(
            Map.of(
                ApplicationStatusDto.DRAFT, 0L,
                ApplicationStatusDto.IN_PROGRESS, 0L,
                ApplicationStatusDto.APPROVED, 0L,
                ApplicationStatusDto.REJECTED, 0L,
                ApplicationStatusDto.SENT_BACK, 0L),
            0L,
            0L,
            0L,
            0L,
            List.of(),
            List.of(),
            List.of());
    given(dashboardQueryUseCase.getDashboardSummary(TEST_USER_ID)).willReturn(summary);

    mockMvc
        .perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(view().name("dashboard"))
        .andExpect(model().attributeExists("summary"))
        .andExpect(model().attribute("activeMenu", "dashboard"));
  }
}
