package app.ninjin.springboottemplate.application.adapter.in.web;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationUseCase.ApplicationDetail;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationUseCase.ApplicationPage;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository.ApplicationTypeReference;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotInDraftException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.RouteResolutionFailedException;
import app.ninjin.springboottemplate.application.domain.RouteTemplateNotConfiguredException;
import app.ninjin.springboottemplate.auth.AuthenticatedUserHolder;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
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

  private final ApplicationUseCase applicationUseCase;
  private final ApplicationTypeReferenceRepository applicationTypeReferenceRepository;
  private final FormFieldReferenceRepository formFieldReferenceRepository;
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
    ApplicationPage appPage = applicationUseCase.listByApplicant(applicantId, statuses, page);

    model.addAttribute("page", appPage);
    model.addAttribute("currentStatus", status);
    model.addAttribute("activeMenu", "applications");
    return "applications/list";
  }

  @GetMapping("/new")
  String newForm(@RequestParam(required = false) @Nullable Long applicationTypeId, Model model) {
    List<ApplicationTypeReference> types = applicationTypeReferenceRepository.findAllEnabled();
    model.addAttribute("applicationTypes", types);
    model.addAttribute("activeMenu", "applications");

    if (applicationTypeId != null) {
      List<FormFieldReference> fields =
          formFieldReferenceRepository.findByApplicationTypeId(applicationTypeId);
      model.addAttribute("formFields", fields);
      model.addAttribute("selectedTypeId", applicationTypeId);
    } else if (!types.isEmpty()) {
      List<FormFieldReference> fields =
          formFieldReferenceRepository.findByApplicationTypeId(types.getFirst().id());
      model.addAttribute("formFields", fields);
      model.addAttribute("selectedTypeId", types.getFirst().id());
    }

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
          applicationUseCase.create(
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
      ApplicationDetail detail = applicationUseCase.findDetailById(id);

      if (!detail.application().applicantId().equals(applicantId)) {
        return "redirect:/applications";
      }
      if (detail.application().status() != ApplicationStatus.DRAFT
          && detail.application().status() != ApplicationStatus.SENT_BACK) {
        return "redirect:/applications/" + id;
      }

      List<FormFieldReference> fields =
          formFieldReferenceRepository.findByApplicationTypeId(
              detail.application().applicationTypeId());

      Map<Long, String> formValueMap = new HashMap<>();
      detail
          .formValues()
          .forEach(
              fv -> {
                if (fv.value() != null) {
                  formValueMap.put(fv.formFieldDefinitionId(), fv.value());
                }
              });

      model.addAttribute("currentApplication", detail.application());
      model.addAttribute("applicationTypeName", detail.applicationTypeName());
      model.addAttribute("formFields", fields);
      model.addAttribute("formValues", formValueMap);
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
      RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("error", msg("validation.error"));
      return "redirect:/applications/" + id + "/edit";
    }

    try {
      Long applicantId = resolveCurrentUserId();
      Map<Long, String> formValues = extractFormValues(allParams);
      applicationUseCase.saveDraft(id, applicantId, command.title(), formValues);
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
      applicationUseCase.submit(id, applicantId);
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
      ApplicationDetail detail = applicationUseCase.findDetailById(id);

      boolean canApprove = false;
      boolean canResubmit = false;
      String currentStepType = null;
      int currentStepOrder = -1;

      if (detail.application().status() == ApplicationStatus.IN_PROGRESS) {
        for (var step : detail.approvalSteps()) {
          if (step.status()
                  == app.ninjin.springboottemplate.application.domain.ApprovalStepStatus.CURRENT
              && step.assigneeId().equals(currentUserId)) {
            canApprove = true;
            currentStepType = step.approvalType().name();
            currentStepOrder = step.stepOrder();
            break;
          }
        }
      }

      if (detail.application().status() == ApplicationStatus.SENT_BACK
          && detail.application().applicantId().equals(currentUserId)) {
        canResubmit = true;
      }

      model.addAttribute("detail", detail);
      model.addAttribute("canApprove", canApprove);
      model.addAttribute("canResubmit", canResubmit);
      model.addAttribute("currentStepType", currentStepType);
      model.addAttribute("currentStepOrder", currentStepOrder);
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
