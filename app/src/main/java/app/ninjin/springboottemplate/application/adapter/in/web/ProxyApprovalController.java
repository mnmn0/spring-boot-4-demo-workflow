package app.ninjin.springboottemplate.application.adapter.in.web;

import app.ninjin.springboottemplate.application.application.port.in.ProxyApprovalUseCase;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.domain.CircularProxyException;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import app.ninjin.springboottemplate.application.domain.ProxyApprovalNotFoundException;
import app.ninjin.springboottemplate.application.domain.ProxyApprovalOverlapException;
import app.ninjin.springboottemplate.application.domain.SelfProxyException;
import app.ninjin.springboottemplate.auth.AuthenticatedUserHolder;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
  private final ApplicantReferenceRepository applicantReferenceRepository;
  private final AuthenticatedUserHolder authenticatedUserHolder;
  private final MessageSource messageSource;

  @GetMapping
  String list(Model model) {
    Long userId = resolveCurrentUserId();
    List<ProxyApproval> proxyApprovals = proxyApprovalUseCase.findByOriginalUserId(userId);
    List<ApplicantReferenceRepository.UserReference> allUsers =
        applicantReferenceRepository.findAllEnabledUsers();

    model.addAttribute("proxyApprovals", proxyApprovals);
    model.addAttribute("userNames", buildUserNameMap(proxyApprovals, allUsers));
    model.addAttribute("currentUserId", userId);
    model.addAttribute("users", allUsers);
    model.addAttribute("activeMenu", "proxyApprovals");
    return "proxy-approvals/list";
  }

  @PostMapping
  String create(
      @Valid CreateProxyApprovalCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("error", msg("validation.error"));
      return "redirect:/proxy-approvals";
    }

    try {
      proxyApprovalUseCase.create(
          command.originalUserId(), command.proxyUserId(), command.startDate(), command.endDate());
      redirectAttributes.addFlashAttribute("success", msg("proxyApproval.created"));
    } catch (SelfProxyException e) {
      redirectAttributes.addFlashAttribute("error", msg("proxyApproval.selfProxy"));
    } catch (ProxyApprovalOverlapException e) {
      redirectAttributes.addFlashAttribute("error", msg("proxyApproval.overlap"));
    } catch (CircularProxyException e) {
      redirectAttributes.addFlashAttribute("error", msg("proxyApproval.circular"));
    }
    return "redirect:/proxy-approvals";
  }

  @PostMapping("/{id}/update")
  String update(
      @PathVariable Long id,
      @Valid UpdateProxyApprovalCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("error", msg("validation.error"));
      return "redirect:/proxy-approvals";
    }

    try {
      Long requesterId = resolveCurrentUserId();
      boolean isAdmin = isAdmin();
      proxyApprovalUseCase.update(
          id, command.proxyUserId(), command.startDate(), command.endDate(), requesterId, isAdmin);
      redirectAttributes.addFlashAttribute("success", msg("proxyApproval.updated"));
    } catch (ProxyApprovalNotFoundException e) {
      redirectAttributes.addFlashAttribute("error", msg("proxyApproval.notFound"));
    } catch (SelfProxyException e) {
      redirectAttributes.addFlashAttribute("error", msg("proxyApproval.selfProxy"));
    } catch (ProxyApprovalOverlapException e) {
      redirectAttributes.addFlashAttribute("error", msg("proxyApproval.overlap"));
    } catch (CircularProxyException e) {
      redirectAttributes.addFlashAttribute("error", msg("proxyApproval.circular"));
    }
    return "redirect:/proxy-approvals";
  }

  @PostMapping("/{id}/delete")
  String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      Long requesterId = resolveCurrentUserId();
      boolean isAdmin = isAdmin();
      proxyApprovalUseCase.delete(id, requesterId, isAdmin);
      redirectAttributes.addFlashAttribute("success", msg("proxyApproval.deleted"));
    } catch (ProxyApprovalNotFoundException e) {
      redirectAttributes.addFlashAttribute("error", msg("proxyApproval.notFound"));
    } catch (IllegalArgumentException e) {
      redirectAttributes.addFlashAttribute("error", msg("proxyApproval.notAuthorized"));
    }
    return "redirect:/proxy-approvals";
  }

  private Long resolveCurrentUserId() {
    String email = authenticatedUserHolder.getCurrentUserEmail();
    return applicantReferenceRepository
        .findUserIdByEmail(email)
        .orElseThrow(() -> new IllegalStateException("ログインユーザーが見つかりません: " + email));
  }

  private boolean isAdmin() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null) {
      return false;
    }
    return auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
  }

  private Map<Long, String> buildUserNameMap(
      List<ProxyApproval> proxyApprovals,
      List<ApplicantReferenceRepository.UserReference> allUsers) {
    Map<Long, String> userIdToName = new HashMap<>();
    for (ApplicantReferenceRepository.UserReference user : allUsers) {
      userIdToName.put(user.id(), user.name());
    }
    Map<Long, String> nameMap = new HashMap<>();
    for (ProxyApproval pa : proxyApprovals) {
      String originalName = userIdToName.get(pa.originalUserId());
      if (originalName != null) {
        nameMap.put(pa.originalUserId(), originalName);
      }
      String proxyName = userIdToName.get(pa.proxyUserId());
      if (proxyName != null) {
        nameMap.put(pa.proxyUserId(), proxyName);
      }
    }
    return nameMap;
  }

  private String msg(String key) {
    return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
  }
}
