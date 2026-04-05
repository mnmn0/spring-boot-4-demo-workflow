package app.ninjin.springboottemplate.application.adapter.in.web;

import app.ninjin.springboottemplate.application.application.port.in.ApprovalCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalQueryUseCase.PendingApprovalPage;
import app.ninjin.springboottemplate.application.domain.ApplicationNotApprovableException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotSentBackException;
import app.ninjin.springboottemplate.application.domain.InvalidSendBackTargetException;
import app.ninjin.springboottemplate.application.domain.NoCurrentStepException;
import app.ninjin.springboottemplate.application.domain.NotCurrentStepAssigneeException;
import app.ninjin.springboottemplate.auth.AuthenticatedUserHolder;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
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

  private final ApprovalQueryUseCase approvalQueryUseCase;
  private final ApprovalCommandUseCase approvalCommandUseCase;
  private final AuthenticatedUserHolder authenticatedUserHolder;
  private final MessageSource messageSource;

  @GetMapping("/approvals")
  String pendingList(@RequestParam(defaultValue = "1") int page, Model model, Locale locale) {
    Long userId = authenticatedUserHolder.getCurrentUserId();
    PendingApprovalPage pendingPage = approvalQueryUseCase.listPendingApprovals(userId, page);

    model.addAttribute("view", pendingPage);
    return "approvals/list";
  }

  @PostMapping("/applications/{id}/approve")
  String approve(
      @PathVariable Long id,
      ApproveCommand command,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    try {
      Long actorId = authenticatedUserHolder.getCurrentUserId();
      approvalCommandUseCase.approve(id, actorId, null, command.comment());
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("approval.approved", null, locale));
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notFound", null, locale));
      return "redirect:/approvals";
    } catch (ApplicationNotApprovableException
        | NotCurrentStepAssigneeException
        | NoCurrentStepException e) {
      addApprovalErrorFlash(e, redirectAttributes, locale);
    }
    return "redirect:/applications/" + id;
  }

  @PostMapping("/applications/{id}/reject")
  String reject(
      @PathVariable Long id,
      @Valid RejectCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("approval.commentRequired", null, locale));
      return "redirect:/applications/" + id;
    }

    try {
      Long actorId = authenticatedUserHolder.getCurrentUserId();
      approvalCommandUseCase.reject(id, actorId, null, command.comment());
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("approval.rejected", null, locale));
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notFound", null, locale));
      return "redirect:/approvals";
    } catch (ApplicationNotApprovableException
        | NotCurrentStepAssigneeException
        | NoCurrentStepException e) {
      addApprovalErrorFlash(e, redirectAttributes, locale);
    }
    return "redirect:/applications/" + id;
  }

  @PostMapping("/applications/{id}/send-back")
  String sendBack(
      @PathVariable Long id,
      @Valid SendBackCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("approval.commentRequired", null, locale));
      return "redirect:/applications/" + id;
    }

    try {
      Long actorId = authenticatedUserHolder.getCurrentUserId();
      approvalCommandUseCase.sendBack(
          id, actorId, null, command.sendBackToStepOrder(), command.comment());
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("approval.sentBack", null, locale));
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notFound", null, locale));
      return "redirect:/approvals";
    } catch (ApplicationNotApprovableException
        | NotCurrentStepAssigneeException
        | NoCurrentStepException
        | InvalidSendBackTargetException e) {
      addApprovalErrorFlash(e, redirectAttributes, locale);
    }
    return "redirect:/applications/" + id;
  }

  @PostMapping("/applications/{id}/resubmit")
  String resubmit(
      @PathVariable Long id,
      @Valid ResubmitCommand command,
      BindingResult bindingResult,
      @RequestParam Map<String, String> allParams,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/applications/" + id + "/edit";
    }

    try {
      Long applicantId = authenticatedUserHolder.getCurrentUserId();
      Map<Long, String> formValues = FormValueExtractor.extract(allParams);
      approvalCommandUseCase.resubmit(id, applicantId, command.title(), formValues);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("approval.resubmitted", null, locale));
      return "redirect:/applications/" + id;
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notFound", null, locale));
      return "redirect:/applications";
    } catch (ApplicationNotSentBackException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("approval.notSentBack", null, locale));
      return "redirect:/applications/" + id;
    } catch (IllegalArgumentException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notFound", null, locale));
      return "redirect:/applications";
    }
  }

  @PostMapping("/applications/{id}/circulate")
  String circulate(@PathVariable Long id, RedirectAttributes redirectAttributes, Locale locale) {
    try {
      Long actorId = authenticatedUserHolder.getCurrentUserId();
      approvalCommandUseCase.circulate(id, actorId, null);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("approval.circulated", null, locale));
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notFound", null, locale));
      return "redirect:/circulations";
    } catch (ApplicationNotApprovableException
        | NotCurrentStepAssigneeException
        | NoCurrentStepException e) {
      addApprovalErrorFlash(e, redirectAttributes, locale);
    }
    return "redirect:/applications/" + id;
  }

  private void addApprovalErrorFlash(
      RuntimeException e, RedirectAttributes redirectAttributes, Locale locale) {
    String key;
    if (e instanceof ApplicationNotApprovableException) {
      key = "approval.notApprovable";
    } else if (e instanceof NotCurrentStepAssigneeException) {
      key = "approval.notAssignee";
    } else if (e instanceof NoCurrentStepException) {
      key = "approval.noCurrentStep";
    } else if (e instanceof InvalidSendBackTargetException) {
      key = "approval.invalidSendBackTarget";
    } else {
      throw new IllegalStateException("Unexpected exception type: " + e.getClass(), e);
    }
    redirectAttributes.addFlashAttribute("error", messageSource.getMessage(key, null, locale));
  }

  @GetMapping("/circulations")
  String circulationList(@RequestParam(defaultValue = "1") int page, Model model, Locale locale) {
    Long userId = authenticatedUserHolder.getCurrentUserId();
    PendingApprovalPage pendingPage = approvalQueryUseCase.listPendingCirculations(userId, page);

    model.addAttribute("view", pendingPage);
    return "circulations/list";
  }
}
