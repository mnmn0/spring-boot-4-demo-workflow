package app.ninjin.springboottemplate.application.adapter.in.web;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.ApplicationDetail;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.ApplicationPage;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.EditFormData;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.NewFormData;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotInDraftException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.RouteResolutionFailedException;
import app.ninjin.springboottemplate.application.domain.RouteTemplateNotConfiguredException;
import app.ninjin.springboottemplate.auth.AuthenticatedUserHolder;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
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

  private final ApplicationCommandUseCase applicationCommandUseCase;
  private final ApplicationQueryUseCase applicationQueryUseCase;
  private final ApplicantReferenceRepository applicantReferenceRepository;
  private final AuthenticatedUserHolder authenticatedUserHolder;
  private final MessageSource messageSource;

  @GetMapping
  String list(
      @RequestParam(required = false) @Nullable String status,
      @RequestParam(defaultValue = "1") int page,
      Model model) {
    Long applicantId = resolveCurrentUserId();

    Set<ApplicationStatus> statuses = parseStatuses(status);
    ApplicationPage appPage = applicationQueryUseCase.listByApplicant(applicantId, statuses, page);

    model.addAttribute("page", appPage);
    model.addAttribute("currentStatus", status);
    model.addAttribute("activeMenu", "applications");
    return "applications/list";
  }

  @GetMapping("/new")
  String newForm(@RequestParam(required = false) @Nullable Long applicationTypeId, Model model) {
    NewFormData formData = applicationQueryUseCase.getNewFormData(applicationTypeId);

    model.addAttribute("applicationTypes", formData.applicationTypes());
    model.addAttribute("formFields", formData.formFields());
    model.addAttribute("selectedTypeId", formData.selectedTypeId());
    model.addAttribute("activeMenu", "applications");
    return "applications/new";
  }

  @PostMapping
  String create(
      @Valid CreateApplicationCommand command,
      BindingResult bindingResult,
      @RequestParam Map<String, String> allParams,
      RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("error", msg("validation.error"));
      return "redirect:/applications/new?applicationTypeId=" + command.applicationTypeId();
    }

    try {
      Long applicantId = resolveCurrentUserId();
      Map<Long, String> formValues = extractFormValues(allParams);

      Application app =
          applicationCommandUseCase.create(
              command.applicationTypeId(), applicantId, command.title(), formValues);
      redirectAttributes.addFlashAttribute("success", msg("application.created"));
      return "redirect:/applications/" + app.id() + "/edit";
    } catch (IllegalArgumentException e) {
      redirectAttributes.addFlashAttribute("error", msg("applicationType.notFound"));
      return "redirect:/applications/new";
    }
  }

  @GetMapping("/{id}/edit")
  String editForm(@PathVariable Long id, Model model) {
    try {
      Long applicantId = resolveCurrentUserId();
      EditFormData formData = applicationQueryUseCase.getEditFormData(id, applicantId);

      if (formData.application().status() != ApplicationStatus.DRAFT
          && formData.application().status() != ApplicationStatus.SENT_BACK) {
        return "redirect:/applications/" + id;
      }

      model.addAttribute("currentApplication", formData.application());
      model.addAttribute("applicationTypeName", formData.applicationTypeName());
      model.addAttribute("formFields", formData.formFields());
      model.addAttribute("formValues", formData.formValueMap());
      model.addAttribute("activeMenu", "applications");
      return "applications/edit";
    } catch (ApplicationNotFoundException e) {
      return "redirect:/applications";
    } catch (IllegalArgumentException e) {
      return "redirect:/applications";
    }
  }

  @PostMapping("/{id}/save-draft")
  String saveDraft(
      @PathVariable Long id,
      @Valid SaveDraftCommand command,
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
      applicationCommandUseCase.saveDraft(id, applicantId, command.title(), formValues);
      redirectAttributes.addFlashAttribute("success", msg("application.draftSaved"));
      return "redirect:/applications/" + id + "/edit";
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute("error", msg("application.notFound"));
      return "redirect:/applications";
    } catch (ApplicationNotInDraftException e) {
      redirectAttributes.addFlashAttribute("error", msg("application.notDraft"));
      return "redirect:/applications/" + id;
    }
  }

  @PostMapping("/{id}/submit")
  String submit(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      Long applicantId = resolveCurrentUserId();
      applicationCommandUseCase.submit(id, applicantId);
      redirectAttributes.addFlashAttribute("success", msg("application.submitted"));
      return "redirect:/applications/" + id;
    } catch (ApplicationNotFoundException e) {
      redirectAttributes.addFlashAttribute("error", msg("application.notFound"));
      return "redirect:/applications";
    } catch (ApplicationNotInDraftException e) {
      redirectAttributes.addFlashAttribute("error", msg("application.notDraft"));
      return "redirect:/applications/" + id;
    } catch (RouteTemplateNotConfiguredException e) {
      redirectAttributes.addFlashAttribute("error", msg("application.noRouteTemplate"));
      return "redirect:/applications/" + id + "/edit";
    } catch (RouteResolutionFailedException e) {
      redirectAttributes.addFlashAttribute("error", msg("application.routeResolutionFailed"));
      return "redirect:/applications/" + id + "/edit";
    }
  }

  @GetMapping("/{id}")
  String detail(@PathVariable Long id, Model model) {
    try {
      Long currentUserId = resolveCurrentUserId();
      ApplicationDetail detail = applicationQueryUseCase.findDetailById(id);

      model.addAttribute("detail", detail);
      model.addAttribute("canApprove", detail.canApprove(currentUserId));
      model.addAttribute("canResubmit", detail.canResubmit(currentUserId));
      model.addAttribute("currentStepType", detail.currentStepType(currentUserId));
      model.addAttribute("currentStepOrder", detail.currentStepOrder(currentUserId));
      model.addAttribute("activeMenu", "applications");
      return "applications/detail";
    } catch (ApplicationNotFoundException e) {
      return "redirect:/applications";
    }
  }

  private Long resolveCurrentUserId() {
    String email = authenticatedUserHolder.getCurrentUserEmail();
    return applicantReferenceRepository
        .findUserIdByEmail(email)
        .orElseThrow(() -> new IllegalStateException("ログインユーザーが見つかりません: " + email));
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
