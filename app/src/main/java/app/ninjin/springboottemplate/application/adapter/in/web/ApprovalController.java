package app.ninjin.springboottemplate.application.adapter.in.web;

import app.ninjin.springboottemplate.application.application.port.in.ApprovalUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalUseCase.PendingApprovalPage;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.domain.ApplicationNotApprovableException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotSentBackException;
import app.ninjin.springboottemplate.application.domain.InvalidSendBackTargetException;
import app.ninjin.springboottemplate.application.domain.NoCurrentStepException;
import app.ninjin.springboottemplate.application.domain.NotCurrentStepAssigneeException;
import app.ninjin.springboottemplate.auth.AuthenticatedUserHolder;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 承認操作画面のコントローラー。 */
@Controller
@RequiredArgsConstructor
class ApprovalController {

  private final ApprovalUseCase approvalUseCase;
  private final ApplicantReferenceRepository applicantReferenceRepository;
  private final AuthenticatedUserHolder authenticatedUserHolder;
  private final MessageSource messageSource;

  @GetMapping("/approvals")
  String pendingList(@RequestParam(defaultValue = "1") int page, Model model) {
    Long userId = resolveCurrentUserId();
    PendingApprovalPage pendingPage = approvalUseCase.listPendingApprovals(userId, page);

    model.addAttribute("page", pendingPage);
    model.addAttribute("activeMenu", "approvals");
    return "approvals/list";
  }

  @PostMapping("/applications/{id}/approve")
  String approve(
      @PathVariable Long id, ApproveCommand command, RedirectAttributes redirectAttributes) {
    try {
      Long actorId = resolveCurrentUserId();
      approvalUseCase.approve(id, actorId, null, command.comment());
      redirectAttributes.addFlashAttribute("success", msg("approval.approved"));
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute("error", msg("application.notFound"));
      return "redirect:/approvals";
    } catch (ApplicationNotApprovableException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.notApprovable"));
    } catch (NotCurrentStepAssigneeException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.notAssignee"));
    } catch (NoCurrentStepException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.noCurrentStep"));
    }
    return "redirect:/applications/" + id;
  }

  @PostMapping("/applications/{id}/reject")
  String reject(
      @PathVariable Long id,
      @Valid RejectCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("error", msg("approval.commentRequired"));
      return "redirect:/applications/" + id;
    }

    try {
      Long actorId = resolveCurrentUserId();
      approvalUseCase.reject(id, actorId, null, command.comment());
      redirectAttributes.addFlashAttribute("success", msg("approval.rejected"));
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute("error", msg("application.notFound"));
      return "redirect:/approvals";
    } catch (ApplicationNotApprovableException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.notApprovable"));
    } catch (NotCurrentStepAssigneeException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.notAssignee"));
    } catch (NoCurrentStepException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.noCurrentStep"));
    }
    return "redirect:/applications/" + id;
  }

  @PostMapping("/applications/{id}/send-back")
  String sendBack(
      @PathVariable Long id,
      @Valid SendBackCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("error", msg("approval.commentRequired"));
      return "redirect:/applications/" + id;
    }

    try {
      Long actorId = resolveCurrentUserId();
      approvalUseCase.sendBack(id, actorId, null, command.sendBackToStepOrder(), command.comment());
      redirectAttributes.addFlashAttribute("success", msg("approval.sentBack"));
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute("error", msg("application.notFound"));
      return "redirect:/approvals";
    } catch (ApplicationNotApprovableException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.notApprovable"));
    } catch (NotCurrentStepAssigneeException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.notAssignee"));
    } catch (NoCurrentStepException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.noCurrentStep"));
    } catch (InvalidSendBackTargetException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.invalidSendBackTarget"));
    }
    return "redirect:/applications/" + id;
  }

  @PostMapping("/applications/{id}/resubmit")
  String resubmit(
      @PathVariable Long id,
      @Valid ResubmitCommand command,
      BindingResult bindingResult,
      @RequestParam Map<String, String> allParams,
      RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("error", msg("validation.error"));
      return "redirect:/applications/" + id + "/edit";
    }

    try {
      Long applicantId = resolveCurrentUserId();
      Map<Long, String> formValues = extractFormValues(allParams);
      approvalUseCase.resubmit(id, applicantId, command.title(), formValues);
      redirectAttributes.addFlashAttribute("success", msg("approval.resubmitted"));
      return "redirect:/applications/" + id;
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute("error", msg("application.notFound"));
      return "redirect:/applications";
    } catch (ApplicationNotSentBackException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.notSentBack"));
      return "redirect:/applications/" + id;
    }
  }

  @PostMapping("/applications/{id}/circulate")
  String circulate(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      Long actorId = resolveCurrentUserId();
      approvalUseCase.circulate(id, actorId, null);
      redirectAttributes.addFlashAttribute("success", msg("approval.circulated"));
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute("error", msg("application.notFound"));
      return "redirect:/circulations";
    } catch (ApplicationNotApprovableException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.notApprovable"));
    } catch (NotCurrentStepAssigneeException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.notAssignee"));
    } catch (NoCurrentStepException e) {
      redirectAttributes.addFlashAttribute("error", msg("approval.noCurrentStep"));
    }
    return "redirect:/applications/" + id;
  }

  @GetMapping("/circulations")
  String circulationList(@RequestParam(defaultValue = "1") int page, Model model) {
    Long userId = resolveCurrentUserId();
    PendingApprovalPage pendingPage = approvalUseCase.listPendingCirculations(userId, page);

    model.addAttribute("page", pendingPage);
    model.addAttribute("activeMenu", "circulations");
    return "circulations/list";
  }

  private Long resolveCurrentUserId() {
    String email = authenticatedUserHolder.getCurrentUserEmail();
    return applicantReferenceRepository
        .findUserIdByEmail(email)
        .orElseThrow(() -> new IllegalStateException("ログインユーザーが見つかりません: " + email));
  }

  private Map<Long, String> extractFormValues(Map<String, String> allParams) {
    Map<Long, String> formValues = new HashMap<>();
    for (Map.Entry<String, String> entry : allParams.entrySet()) {
      if (entry.getKey().startsWith("field_")) {
        try {
          Long fieldId = Long.parseLong(entry.getKey().substring(6));
          formValues.put(fieldId, entry.getValue());
        } catch (NumberFormatException e) {
          // ignore non-numeric field keys
        }
      }
    }
    return formValues;
  }

  private String msg(String key) {
    return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
  }
}
