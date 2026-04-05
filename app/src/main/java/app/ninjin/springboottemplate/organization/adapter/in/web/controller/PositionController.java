package app.ninjin.springboottemplate.organization.adapter.in.web.controller;

import app.ninjin.springboottemplate.organization.adapter.in.web.command.CreatePositionCommand;
import app.ninjin.springboottemplate.organization.adapter.in.web.command.UpdatePositionCommand;
import app.ninjin.springboottemplate.organization.application.port.in.PositionUseCase;
import app.ninjin.springboottemplate.organization.domain.PositionNotFoundException;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 役職管理画面のコントローラー。 */
@Controller
@RequestMapping("/positions")
public class PositionController {

  private final PositionUseCase positionUseCase;
  private final MessageSource messageSource;

  PositionController(PositionUseCase positionUseCase, MessageSource messageSource) {
    this.positionUseCase = positionUseCase;
    this.messageSource = messageSource;
  }

  @GetMapping
  String index(Model model) {
    model.addAttribute("positions", positionUseCase.findAll());
    return "positions";
  }

  @PostMapping
  String create(
      @Valid CreatePositionCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/positions";
    }
    positionUseCase.create(command.name(), command.level());
    redirectAttributes.addFlashAttribute(
        "success",
        messageSource.getMessage("position.created", new Object[] {command.name()}, locale));
    return "redirect:/positions";
  }

  @PostMapping("/{id}/edit")
  String update(
      @PathVariable Long id,
      @Valid UpdatePositionCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/positions";
    }
    try {
      positionUseCase.update(id, command.name(), command.level());
      redirectAttributes.addFlashAttribute(
          "success",
          messageSource.getMessage("position.updated", new Object[] {command.name()}, locale));
    } catch (PositionNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("position.notFound", null, locale));
    }
    return "redirect:/positions";
  }

  @PostMapping("/{id}/delete")
  String delete(@PathVariable Long id, RedirectAttributes redirectAttributes, Locale locale) {
    try {
      positionUseCase.delete(id);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("position.deleted", null, locale));
    } catch (PositionNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("position.notFound", null, locale));
    }
    return "redirect:/positions";
  }
}
