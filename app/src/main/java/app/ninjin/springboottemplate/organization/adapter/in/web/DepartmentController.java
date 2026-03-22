package app.ninjin.springboottemplate.organization.adapter.in.web;

import app.ninjin.springboottemplate.organization.application.port.in.DepartmentUseCase;
import app.ninjin.springboottemplate.organization.domain.CircularReferenceException;
import app.ninjin.springboottemplate.organization.domain.DepartmentNotFoundException;
import app.ninjin.springboottemplate.organization.domain.HasChildDepartmentsException;
import app.ninjin.springboottemplate.organization.domain.MaxDepthExceededException;
import org.jspecify.annotations.Nullable;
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

  DepartmentController(DepartmentUseCase departmentUseCase) {
    this.departmentUseCase = departmentUseCase;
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
      RedirectAttributes redirectAttributes) {
    try {
      departmentUseCase.create(name, parentDepartmentId);
      redirectAttributes.addFlashAttribute("success", "部署「" + name + "」を作成しました");
    } catch (DepartmentNotFoundException | MaxDepthExceededException e) {
      redirectAttributes.addFlashAttribute("error", e.getMessage());
    }
    return "redirect:/departments";
  }

  @PostMapping("/{id}/edit")
  String update(
      @PathVariable Long id, @RequestParam String name, RedirectAttributes redirectAttributes) {
    try {
      var existing = departmentUseCase.findById(id);
      if (existing.isEmpty()) {
        redirectAttributes.addFlashAttribute("error", "部署が見つかりません");
        return "redirect:/departments";
      }
      departmentUseCase.update(id, name, existing.get().parentDepartmentId());
      redirectAttributes.addFlashAttribute("success", "部署「" + name + "」を更新しました");
    } catch (DepartmentNotFoundException
        | CircularReferenceException
        | MaxDepthExceededException e) {
      redirectAttributes.addFlashAttribute("error", e.getMessage());
    }
    return "redirect:/departments";
  }

  @PostMapping("/{id}/delete")
  String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      departmentUseCase.delete(id);
      redirectAttributes.addFlashAttribute("success", "部署を削除しました");
    } catch (DepartmentNotFoundException | HasChildDepartmentsException e) {
      redirectAttributes.addFlashAttribute("error", e.getMessage());
    }
    return "redirect:/departments";
  }
}
