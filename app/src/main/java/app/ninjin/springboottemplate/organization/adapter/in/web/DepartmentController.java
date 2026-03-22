package app.ninjin.springboottemplate.organization.adapter.in.web;

import app.ninjin.springboottemplate.organization.application.port.in.DepartmentUseCase;
import app.ninjin.springboottemplate.organization.domain.CircularReferenceException;
import app.ninjin.springboottemplate.organization.domain.DepartmentNotFoundException;
import app.ninjin.springboottemplate.organization.domain.HasChildDepartmentsException;
import app.ninjin.springboottemplate.organization.domain.MaxDepthExceededException;
import java.util.Locale;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 部署管理画面のコントローラー。 */
@Controller
@RequestMapping("/departments")
public class DepartmentController {

  private final DepartmentUseCase departmentUseCase;
  private final MessageSource messageSource;

  DepartmentController(DepartmentUseCase departmentUseCase, MessageSource messageSource) {
    this.departmentUseCase = departmentUseCase;
    this.messageSource = messageSource;
  }

  @GetMapping
  String index(Model model) {
    model.addAttribute("departments", DepartmentView.flatten(departmentUseCase.getTree()));
    model.addAttribute("allDepartments", departmentUseCase.findAll());
    model.addAttribute("activeMenu", "departments");
    return "departments";
  }

  @PostMapping
  String create(
      @RequestParam String name,
      @RequestParam @Nullable Long parentDepartmentId,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    try {
      departmentUseCase.create(name, parentDepartmentId);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("department.created", new Object[] {name}, locale));
    } catch (DepartmentNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("department.notFound", null, locale));
    } catch (MaxDepthExceededException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("department.maxDepthExceeded", null, locale));
    }
    return "redirect:/departments";
  }

  @PostMapping("/{id}/edit")
  String update(
      @PathVariable Long id,
      @RequestParam String name,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    try {
      Optional<app.ninjin.springboottemplate.organization.domain.Department> existing =
          departmentUseCase.findById(id);
      if (existing.isEmpty()) {
        redirectAttributes.addFlashAttribute(
            "error", messageSource.getMessage("department.notFound", null, locale));
        return "redirect:/departments";
      }
      departmentUseCase.update(id, name, existing.get().parentDepartmentId());
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("department.updated", new Object[] {name}, locale));
    } catch (DepartmentNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("department.notFound", null, locale));
    } catch (CircularReferenceException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("department.circularReference", null, locale));
    } catch (MaxDepthExceededException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("department.maxDepthExceeded", null, locale));
    }
    return "redirect:/departments";
  }

  @PostMapping("/{id}/delete")
  String delete(@PathVariable Long id, RedirectAttributes redirectAttributes, Locale locale) {
    try {
      departmentUseCase.delete(id);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("department.deleted", null, locale));
    } catch (DepartmentNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("department.notFound", null, locale));
    } catch (HasChildDepartmentsException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("department.hasChildren", null, locale));
    }
    return "redirect:/departments";
  }
}
