package app.ninjin.springboottemplate.master.adapter.in.web.controller;

import app.ninjin.springboottemplate.master.adapter.in.web.command.CreateApplicationTypeCommand;
import app.ninjin.springboottemplate.master.adapter.in.web.command.UpdateApplicationTypeCommand;
import app.ninjin.springboottemplate.master.application.port.in.ApplicationTypeUseCase;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNameAlreadyExistsException;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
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

/** 申請種別管理画面のコントローラー。 */
@Controller
@RequestMapping("/application-types")
@RequiredArgsConstructor
public class ApplicationTypeController {

  private final ApplicationTypeUseCase applicationTypeUseCase;
  private final MessageSource messageSource;

  /** 申請種別一覧ページを表示する。 */
  @GetMapping
  String index(Model model) {
    model.addAttribute("applicationTypes", applicationTypeUseCase.findAll());
    return "application-types";
  }

  /** 申請種別を新規作成する。 */
  @PostMapping
  String create(
      @Valid CreateApplicationTypeCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/application-types";
    }
    try {
      applicationTypeUseCase.create(command.name(), command.description());
      redirectAttributes.addFlashAttribute(
          "success",
          messageSource.getMessage(
              "applicationType.created", new Object[] {command.name()}, locale));
    } catch (ApplicationTypeNameAlreadyExistsException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("applicationType.nameExists", null, locale));
    }
    return "redirect:/application-types";
  }

  /** 申請種別の情報を更新する。 */
  @PostMapping("/{id}/edit")
  String update(
      @PathVariable Long id,
      @Valid UpdateApplicationTypeCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/application-types";
    }
    try {
      applicationTypeUseCase.update(id, command.name(), command.description());
      redirectAttributes.addFlashAttribute(
          "success",
          messageSource.getMessage(
              "applicationType.updated", new Object[] {command.name()}, locale));
    } catch (ApplicationTypeNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("applicationType.notFound", null, locale));
    } catch (ApplicationTypeNameAlreadyExistsException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("applicationType.nameExists", null, locale));
    }
    return "redirect:/application-types";
  }

  /** 申請種別の有効/無効を切り替える。 */
  @PostMapping("/{id}/toggle-enabled")
  String toggleEnabled(
      @PathVariable Long id, RedirectAttributes redirectAttributes, Locale locale) {
    try {
      applicationTypeUseCase.toggleEnabled(id);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("applicationType.toggledEnabled", null, locale));
    } catch (ApplicationTypeNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("applicationType.notFound", null, locale));
    }
    return "redirect:/application-types";
  }
}
