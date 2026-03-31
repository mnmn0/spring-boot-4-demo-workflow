package app.ninjin.springboottemplate.user.adapter.in.web;

import app.ninjin.springboottemplate.organization.application.port.in.DepartmentUseCase;
import app.ninjin.springboottemplate.organization.application.port.in.PositionUseCase;
import app.ninjin.springboottemplate.user.application.port.in.UserUseCase;
import app.ninjin.springboottemplate.user.domain.EmailAlreadyExistsException;
import app.ninjin.springboottemplate.user.domain.UserNotFoundException;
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

  private final UserUseCase userUseCase;
  private final DepartmentUseCase departmentUseCase;
  private final PositionUseCase positionUseCase;
  private final MessageSource messageSource;

  /** ユーザー一覧画面を表示する。 */
  @GetMapping
  String index(Model model) {
    model.addAttribute("users", userUseCase.findAll());
    model.addAttribute("departments", departmentUseCase.findAll());
    model.addAttribute("positions", positionUseCase.findAll());
    model.addAttribute("activeMenu", "users");
    return "users";
  }

  /** 新規ユーザーを作成し、一覧画面へリダイレクトする。 */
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
      userUseCase.create(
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

  /** ユーザー情報を更新し、一覧画面へリダイレクトする。 */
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
      userUseCase.update(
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

  /** パスワードをリセットし、一覧画面へリダイレクトする。 */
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
      userUseCase.resetPassword(id, command.password());
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("user.passwordReset", null, locale));
    } catch (UserNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("user.notFound", null, locale));
    }
    return "redirect:/users";
  }

  /** ユーザーの有効/無効を切り替え、一覧画面へリダイレクトする。 */
  @PostMapping("/{id}/toggle-enabled")
  String toggleEnabled(
      @PathVariable Long id, RedirectAttributes redirectAttributes, Locale locale) {
    try {
      userUseCase.toggleEnabled(id);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("user.toggledEnabled", null, locale));
    } catch (UserNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("user.notFound", null, locale));
    }
    return "redirect:/users";
  }
}
