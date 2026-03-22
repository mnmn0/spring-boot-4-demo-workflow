package app.ninjin.springboottemplate.user;

import app.ninjin.springboottemplate.organization.application.port.in.DepartmentUseCase;
import app.ninjin.springboottemplate.organization.application.port.in.PositionUseCase;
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

/** ユーザー管理画面のコントローラー。管理者のみアクセス可能。 */
@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;
  private final DepartmentUseCase departmentUseCase;
  private final PositionUseCase positionUseCase;
  private final MessageSource messageSource;

  @GetMapping
  String index(Model model) {
    model.addAttribute("users", userService.findAll());
    model.addAttribute("departments", departmentUseCase.findAll());
    model.addAttribute("positions", positionUseCase.findAll());
    model.addAttribute("activeMenu", "users");
    return "users";
  }

  @PostMapping
  String create(
      @Valid CreateUserCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/users";
    }
    try {
      userService.create(
          command.name(),
          command.email(),
          command.password(),
          command.departmentId(),
          command.positionId(),
          command.role());
      redirectAttributes.addFlashAttribute(
          "success",
          messageSource.getMessage("user.created", new Object[] {command.name()}, locale));
    } catch (EmailAlreadyExistsException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("user.emailExists", null, locale));
    }
    return "redirect:/users";
  }

  @PostMapping("/{id}/edit")
  String update(
      @PathVariable Long id,
      @Valid UpdateUserCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/users";
    }
    try {
      userService.update(
          id,
          command.name(),
          command.email(),
          command.departmentId(),
          command.positionId(),
          command.role());
      redirectAttributes.addFlashAttribute(
          "success",
          messageSource.getMessage("user.updated", new Object[] {command.name()}, locale));
    } catch (UserNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("user.notFound", null, locale));
    } catch (EmailAlreadyExistsException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("user.emailExists", null, locale));
    }
    return "redirect:/users";
  }

  @PostMapping("/{id}/password")
  String resetPassword(
      @PathVariable Long id,
      @Valid ResetPasswordCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/users";
    }
    try {
      userService.resetPassword(id, command.password());
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("user.passwordReset", null, locale));
    } catch (UserNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("user.notFound", null, locale));
    }
    return "redirect:/users";
  }

  @PostMapping("/{id}/toggle-enabled")
  String toggleEnabled(
      @PathVariable Long id, RedirectAttributes redirectAttributes, Locale locale) {
    try {
      userService.toggleEnabled(id);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("user.toggledEnabled", null, locale));
    } catch (UserNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("user.notFound", null, locale));
    }
    return "redirect:/users";
  }
}
