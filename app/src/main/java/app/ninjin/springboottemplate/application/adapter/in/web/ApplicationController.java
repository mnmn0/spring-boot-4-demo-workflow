package app.ninjin.springboottemplate.application.adapter.in.web;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationUseCase.ApplicationDetailView;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationUseCase.ApplicationPage;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationUseCase.EditFormData;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationUseCase.NewFormData;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotInDraftException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.RouteResolutionFailedException;
import app.ninjin.springboottemplate.application.domain.RouteTemplateNotConfiguredException;
import app.ninjin.springboottemplate.auth.AuthenticatedUserHolder;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 申請画面のコントローラー。 */
@Controller
@RequestMapping("/applications")
@RequiredArgsConstructor
class ApplicationController {

  private static final Set<ApplicationStatus> DEFAULT_STATUSES =
      Set.of(ApplicationStatus.DRAFT, ApplicationStatus.IN_PROGRESS);

  private final ApplicationUseCase applicationUseCase;
  private final AuthenticatedUserHolder authenticatedUserHolder;
  private final MessageSource messageSource;

  @GetMapping
  String list(
      @RequestParam(required = false) @Nullable String status,
      @RequestParam(defaultValue = "1") int page,
      Model model,
      Locale locale) {
    Long applicantId = authenticatedUserHolder.getCurrentUserId();

    Set<ApplicationStatus> statuses = parseStatuses(status);
    ApplicationPage appPage = applicationUseCase.listByApplicant(applicantId, statuses, page);

    model.addAttribute("page", appPage);
    model.addAttribute("currentStatus", status);
    model.addAttribute("activeMenu", "applications");
    return "applications/list";
  }

  @GetMapping("/new")
  String newForm(
      @RequestParam(required = false) @Nullable Long applicationTypeId,
      Model model,
      Locale locale) {
    NewFormData data = applicationUseCase.loadNewFormData(applicationTypeId);

    model.addAttribute("applicationTypes", data.applicationTypes());
    model.addAttribute("formFields", data.formFields());
    model.addAttribute("selectedTypeId", data.selectedTypeId());
    model.addAttribute("activeMenu", "applications");
    return "applications/new";
  }

  @PostMapping
  String create(
      @Valid CreateApplicationCommand command,
      BindingResult bindingResult,
      @RequestParam Map<String, String> allParams,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/applications/new?applicationTypeId=" + command.applicationTypeId();
    }

    try {
      Long applicantId = authenticatedUserHolder.getCurrentUserId();
      Map<Long, String> formValues = FormValueExtractor.extract(allParams);

      Application app =
          applicationUseCase.create(
              command.applicationTypeId(), applicantId, command.title(), formValues);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("application.created", null, locale));
      return "redirect:/applications/" + app.id() + "/edit";
    } catch (IllegalArgumentException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("applicationType.notFound", null, locale));
      return "redirect:/applications/new";
    }
  }

  @GetMapping("/{id}/edit")
  String editForm(@PathVariable Long id, Model model, Locale locale) {
    try {
      Long applicantId = authenticatedUserHolder.getCurrentUserId();
      EditFormData data = applicationUseCase.loadEditFormData(id, applicantId);

      if (!data.application().applicantId().equals(applicantId)) {
        return "redirect:/applications";
      }
      if (data.application().status() != ApplicationStatus.DRAFT
          && data.application().status() != ApplicationStatus.SENT_BACK) {
        return "redirect:/applications/" + id;
      }

      model.addAttribute("currentApplication", data.application());
      model.addAttribute("applicationTypeName", data.applicationTypeName());
      model.addAttribute("formFields", data.formFields());
      model.addAttribute("formValues", data.formValues());
      model.addAttribute("activeMenu", "applications");
      return "applications/edit";
    } catch (ApplicationNotFoundException e) {
      return "redirect:/applications";
    }
  }

  @PostMapping("/{id}/save-draft")
  String saveDraft(
      @PathVariable Long id,
      @Valid SaveDraftCommand command,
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
      applicationUseCase.saveDraft(id, applicantId, command.title(), formValues);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("application.draftSaved", null, locale));
      return "redirect:/applications/" + id + "/edit";
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notFound", null, locale));
      return "redirect:/applications";
    } catch (ApplicationNotInDraftException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notDraft", null, locale));
      return "redirect:/applications/" + id;
    }
  }

  @PostMapping("/{id}/submit")
  String submit(@PathVariable Long id, RedirectAttributes redirectAttributes, Locale locale) {
    try {
      Long applicantId = authenticatedUserHolder.getCurrentUserId();
      applicationUseCase.submit(id, applicantId);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("application.submitted", null, locale));
      return "redirect:/applications/" + id;
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notFound", null, locale));
      return "redirect:/applications";
    } catch (ApplicationNotInDraftException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.notDraft", null, locale));
      return "redirect:/applications/" + id;
    } catch (RouteTemplateNotConfiguredException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.noRouteTemplate", null, locale));
      return "redirect:/applications/" + id + "/edit";
    } catch (RouteResolutionFailedException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("application.routeResolutionFailed", null, locale));
      return "redirect:/applications/" + id + "/edit";
    }
  }

  @GetMapping("/{id}")
  String detail(@PathVariable Long id, Model model, Locale locale) {
    try {
      Long currentUserId = authenticatedUserHolder.getCurrentUserId();
      ApplicationDetailView view = applicationUseCase.findDetailForUser(id, currentUserId);

      model.addAttribute("detail", view.detail());
      model.addAttribute("canApprove", view.canApprove());
      model.addAttribute("canResubmit", view.canResubmit());
      model.addAttribute("currentStepType", view.currentStepType());
      model.addAttribute("currentStepOrder", view.currentStepOrder());
      model.addAttribute("activeMenu", "applications");
      return "applications/detail";
    } catch (ApplicationNotFoundException e) {
      return "redirect:/applications";
    }
  }

  private Set<ApplicationStatus> parseStatuses(@Nullable String status) {
    if (status == null || status.isBlank()) {
      return DEFAULT_STATUSES;
    }
    try {
      return Set.of(ApplicationStatus.valueOf(status));
    } catch (IllegalArgumentException e) {
      return DEFAULT_STATUSES;
    }
  }
}
