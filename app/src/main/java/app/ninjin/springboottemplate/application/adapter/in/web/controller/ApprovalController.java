package app.ninjin.springboottemplate.application.adapter.in.web.controller;

import app.ninjin.springboottemplate.application.adapter.in.web.command.ApproveCommand;
import app.ninjin.springboottemplate.application.adapter.in.web.command.RejectCommand;
import app.ninjin.springboottemplate.application.adapter.in.web.command.ResubmitCommand;
import app.ninjin.springboottemplate.application.adapter.in.web.command.SendBackCommand;
import app.ninjin.springboottemplate.application.adapter.in.web.support.FormValueExtractor;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalPageDto;
import app.ninjin.springboottemplate.application.domain.ApplicationNotApprovableException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotSentBackException;
import app.ninjin.springboottemplate.application.domain.InvalidSendBackTargetException;
import app.ninjin.springboottemplate.application.domain.NoCurrentStepException;
import app.ninjin.springboottemplate.application.domain.NotCurrentStepAssigneeException;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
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

  private final ApplicationQueryUseCase applicationQueryUseCase;
  private final ApprovalUseCase approvalUseCase;
  private final AuthenticatedUserHolder authenticatedUserHolder;
  private final MessageSource messageSource;

  @GetMapping("/approvals")
  String pendingList(
      @RequestParam(required = false) @Nullable Long applicationTypeId,
      @RequestParam(required = false) @Nullable String applicantName,
      @RequestParam(defaultValue = "1") int page,
      Model model,
      Locale locale) {
    Long userId = authenticatedUserHolder.getCurrentUserId();
    PendingApprovalPageDto pendingPage =
        approvalUseCase.listPendingApprovals(userId, applicationTypeId, applicantName, page);

    model.addAttribute("page", pendingPage);
    model.addAttribute("currentTypeId", applicationTypeId);
    model.addAttribute("currentApplicantName", applicantName);
    model.addAttribute("applicationTypes", applicationQueryUseCase.listApplicationTypes());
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
      approvalUseCase.approve(id, actorId, null, command.comment());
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
      approvalUseCase.reject(id, actorId, null, command.comment());
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("approval.rejected", null, locale));
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notFound", null, locale));
      return "redirect:/approvals";
    } catch (ApplicationNotApprovableException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("approval.notApprovable", null, locale));
    } catch (NotCurrentStepAssigneeException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("approval.notAssignee", null, locale));
    } catch (NoCurrentStepException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("approval.noCurrentStep", null, locale));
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
      approvalUseCase.sendBack(id, actorId, null, command.sendBackToStepOrder(), command.comment());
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
      approvalUseCase.resubmit(id, applicantId, command.title(), formValues);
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
      approvalUseCase.circulate(id, actorId, null);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("approval.circulated", null, locale));
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notFound", null, locale));
      return "redirect:/circulations";
    } catch (ApplicationNotApprovableException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("approval.notApprovable", null, locale));
    } catch (NotCurrentStepAssigneeException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("approval.notAssignee", null, locale));
    } catch (NoCurrentStepException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("approval.noCurrentStep", null, locale));
    }
    return "redirect:/applications/" + id;
  }

  @GetMapping("/circulations")
  String circulationList(@RequestParam(defaultValue = "1") int page, Model model, Locale locale) {
    Long userId = authenticatedUserHolder.getCurrentUserId();
    PendingApprovalPageDto pendingPage = approvalUseCase.listPendingCirculations(userId, page);

    model.addAttribute("page", pendingPage);
    return "circulations/list";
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
}
