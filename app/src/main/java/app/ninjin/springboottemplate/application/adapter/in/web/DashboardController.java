package app.ninjin.springboottemplate.application.adapter.in.web;

import app.ninjin.springboottemplate.application.application.port.in.DashboardQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.DashboardQueryUseCase.DashboardSummary;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** ダッシュボード画面のコントローラー。 */
@Controller
@RequiredArgsConstructor
class DashboardController {

  private final DashboardQueryUseCase dashboardQueryUseCase;
  private final AuthenticatedUserHolder authenticatedUserHolder;

  @GetMapping("/")
  String dashboard(Model model) {
    Long userId = authenticatedUserHolder.getCurrentUserId();
    DashboardSummary summary = dashboardQueryUseCase.getDashboardSummary(userId);

    model.addAttribute("summary", summary);
    model.addAttribute("activeMenu", "dashboard");
    return "dashboard";
  }
}
