package app.ninjin.springboottemplate.application.adapter.in.web;

import app.ninjin.springboottemplate.application.application.port.in.ProxyApprovalUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ProxyApprovalUseCase.ProxyApprovalListData;
import app.ninjin.springboottemplate.application.domain.CircularProxyException;
import app.ninjin.springboottemplate.application.domain.ProxyApprovalNotFoundException;
import app.ninjin.springboottemplate.application.domain.ProxyApprovalOverlapException;
import app.ninjin.springboottemplate.application.domain.SelfProxyException;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 代理承認設定画面のコントローラー。 */
@Controller
@RequestMapping("/proxy-approvals")
@RequiredArgsConstructor
class ProxyApprovalController {

  private final ProxyApprovalUseCase proxyApprovalUseCase;
  private final AuthenticatedUserHolder authenticatedUserHolder;
  private final MessageSource messageSource;

  @GetMapping
  String list(Model model, Locale locale) {
    Long userId = authenticatedUserHolder.getCurrentUserId();
    ProxyApprovalListData data = proxyApprovalUseCase.loadListData(userId);

    model.addAttribute("proxyApprovals", data.proxyApprovals());
    model.addAttribute("userNames", data.userNames());
    model.addAttribute("currentUserId", data.currentUserId());
    model.addAttribute("users", data.users());
    model.addAttribute("activeMenu", "proxyApprovals");
    return "proxy-approvals/list";
  }

  @PostMapping
  String create(
      @Valid CreateProxyApprovalCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/proxy-approvals";
    }

    try {
      proxyApprovalUseCase.create(
          command.originalUserId(), command.proxyUserId(), command.startDate(), command.endDate());
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("proxyApproval.created", null, locale));
    } catch (SelfProxyException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("proxyApproval.selfProxy", null, locale));
    } catch (ProxyApprovalOverlapException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("proxyApproval.overlap", null, locale));
    } catch (CircularProxyException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("proxyApproval.circular", null, locale));
    }
    return "redirect:/proxy-approvals";
  }

  @PostMapping("/{id}/update")
  String update(
      @PathVariable Long id,
      @Valid UpdateProxyApprovalCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/proxy-approvals";
    }

    try {
      Long requesterId = authenticatedUserHolder.getCurrentUserId();
      boolean isAdmin = authenticatedUserHolder.isCurrentUserAdmin();
      proxyApprovalUseCase.update(
          id, command.proxyUserId(), command.startDate(), command.endDate(), requesterId, isAdmin);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("proxyApproval.updated", null, locale));
    } catch (ProxyApprovalNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("proxyApproval.notFound", null, locale));
    } catch (SelfProxyException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("proxyApproval.selfProxy", null, locale));
    } catch (ProxyApprovalOverlapException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("proxyApproval.overlap", null, locale));
    } catch (CircularProxyException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("proxyApproval.circular", null, locale));
    }
    return "redirect:/proxy-approvals";
  }

  @PostMapping("/{id}/delete")
  String delete(@PathVariable Long id, RedirectAttributes redirectAttributes, Locale locale) {
    try {
      Long requesterId = authenticatedUserHolder.getCurrentUserId();
      boolean isAdmin = authenticatedUserHolder.isCurrentUserAdmin();
      proxyApprovalUseCase.delete(id, requesterId, isAdmin);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("proxyApproval.deleted", null, locale));
    } catch (ProxyApprovalNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("proxyApproval.notFound", null, locale));
    } catch (IllegalArgumentException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("proxyApproval.notAuthorized", null, locale));
    }
    return "redirect:/proxy-approvals";
  }
}
