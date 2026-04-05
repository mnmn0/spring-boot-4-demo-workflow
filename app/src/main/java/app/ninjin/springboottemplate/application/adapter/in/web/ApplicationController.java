package app.ninjin.springboottemplate.application.adapter.in.web;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.ApplicationDetail;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.ApplicationPage;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.EditFormData;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.NewFormData;
import app.ninjin.springboottemplate.application.application.presenter.ApplicationDetailPresenter;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotInDraftException;
import app.ninjin.springboottemplate.application.domain.RouteResolutionFailedException;
import app.ninjin.springboottemplate.application.domain.RouteTemplateNotConfiguredException;
import app.ninjin.springboottemplate.auth.AuthenticatedUserHolder;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 申請画面のコントローラー。 */
@Controller
@RequestMapping("/applications")
@RequiredArgsConstructor
class ApplicationController {

  private final ApplicationCommandUseCase applicationCommandUseCase;
  private final ApplicationQueryUseCase applicationQueryUseCase;
  private final ApplicationDetailPresenter applicationDetailPresenter;
  private final AuthenticatedUserHolder authenticatedUserHolder;
  private final MessageSource messageSource;

  @GetMapping
  String list(
      @RequestParam(required = false) @Nullable String status,
      @RequestParam(defaultValue = "1") int page,
      Model model,
      Locale locale) {
    Long applicantId = authenticatedUserHolder.getCurrentUserId();
    ApplicationPage appPage = applicationQueryUseCase.listByApplicant(applicantId, status, page);

    model.addAttribute("view", new ApplicationListView(appPage, status));
    return "applications/list";
  }

  @GetMapping("/new")
  String newForm(
      @RequestParam(required = false) @Nullable Long applicationTypeId,
      Model model,
      Locale locale) {
    NewFormData formData = applicationQueryUseCase.getNewFormData(applicationTypeId);

    model.addAttribute("view", formData);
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
      EditFormData formData = applicationQueryUseCase.getEditFormData(id, applicantId);

      if (!formData.canEdit()) {
        return "redirect:/applications/" + id;
      }

      model.addAttribute("view", formData);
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
      ApplicationDetail detail = applicationQueryUseCase.findDetailById(id);
      model.addAttribute("view", applicationDetailPresenter.toView(detail));
      return "applications/detail";
    } catch (ApplicationNotFoundException e) {
      return "redirect:/applications";
    }
  }
}
