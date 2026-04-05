package app.ninjin.springboottemplate.application.adapter.in.web;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationDetailDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationPageDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.EditFormDataDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.NewFormDataDto;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotInDraftException;
import app.ninjin.springboottemplate.application.domain.RouteResolutionFailedException;
import app.ninjin.springboottemplate.application.domain.RouteTemplateNotConfiguredException;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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

  private static final Set<ApplicationStatusDto> DEFAULT_STATUSES =
      Set.of(ApplicationStatusDto.DRAFT, ApplicationStatusDto.IN_PROGRESS);

  private final ApplicationCommandUseCase applicationCommandUseCase;
  private final ApplicationQueryUseCase applicationQueryUseCase;
  private final AuthenticatedUserHolder authenticatedUserHolder;
  private final MessageSource messageSource;

  @GetMapping
  String list(
      @RequestParam(required = false) @Nullable String status,
      @RequestParam(required = false) @Nullable Long applicationTypeId,
      @RequestParam(required = false) @Nullable String dateFrom,
      @RequestParam(required = false) @Nullable String dateTo,
      @RequestParam(defaultValue = "1") int page,
      Model model,
      Locale locale) {
    Long applicantId = authenticatedUserHolder.getCurrentUserId();

    Set<ApplicationStatusDto> statuses = parseStatuses(status);
    LocalDate parsedDateFrom = parseDate(dateFrom);
    LocalDate parsedDateTo = parseDate(dateTo);

    ApplicationPageDto appPage =
        applicationQueryUseCase.listByApplicant(
            applicantId, statuses, applicationTypeId, parsedDateFrom, parsedDateTo, page);

    model.addAttribute("page", appPage);
    model.addAttribute("currentStatus", status);
    model.addAttribute("currentTypeId", applicationTypeId);
    model.addAttribute("currentDateFrom", dateFrom);
    model.addAttribute("currentDateTo", dateTo);
    model.addAttribute("applicationTypes", applicationQueryUseCase.listApplicationTypes());
    model.addAttribute("activeMenu", "applications");
    return "applications/list";
  }

  @GetMapping("/new")
  String newForm(
      @RequestParam(required = false) @Nullable Long applicationTypeId,
      Model model,
      Locale locale) {
    NewFormDataDto formData = applicationQueryUseCase.getNewFormData(applicationTypeId);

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

      ApplicationDto app =
          applicationCommandUseCase.create(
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
      EditFormDataDto formData = applicationQueryUseCase.getEditFormData(id, applicantId);

      if (formData.application().status() != ApplicationStatusDto.DRAFT
          && formData.application().status() != ApplicationStatusDto.SENT_BACK) {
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
      applicationCommandUseCase.saveDraft(id, applicantId, command.title(), formValues);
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
      applicationCommandUseCase.submit(id, applicantId);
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
      ApplicationDetailDto detail = applicationQueryUseCase.findDetailById(id);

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

  private static @Nullable LocalDate parseDate(@Nullable String date) {
    if (date == null || date.isBlank()) {
      return null;
    }
    try {
      return LocalDate.parse(date);
    } catch (DateTimeParseException e) {
      return null;
    }
  }

  private Set<ApplicationStatusDto> parseStatuses(@Nullable String status) {
    if (status == null || status.isBlank()) {
      return DEFAULT_STATUSES;
    }
    try {
      return Set.of(ApplicationStatusDto.valueOf(status));
    } catch (IllegalArgumentException e) {
      return DEFAULT_STATUSES;
    }
  }
}
