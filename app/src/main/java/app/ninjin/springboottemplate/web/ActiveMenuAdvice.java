package app.ninjin.springboottemplate.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** 全Controller共通でactiveMenuをModelに自動設定するAdvice（横断的関心事）。 */
@ControllerAdvice
class ActiveMenuAdvice {

  @ModelAttribute("activeMenu")
  String activeMenu(HttpServletRequest request) {
    String path = request.getRequestURI();
    if (path.startsWith("/approvals")) {
      return "approvals";
    }
    if (path.startsWith("/circulations")) {
      return "circulations";
    }
    if (path.startsWith("/proxy-approvals")) {
      return "proxyApprovals";
    }
    if (path.startsWith("/application-types")) {
      return "applicationTypes";
    }
    if (path.startsWith("/applications")) {
      return "applications";
    }
    if (path.startsWith("/departments")) {
      return "departments";
    }
    if (path.startsWith("/positions")) {
      return "positions";
    }
    if (path.startsWith("/users")) {
      return "users";
    }
    if (path.startsWith("/notifications")) {
      return "notifications";
    }
    return "dashboard";
  }
}
