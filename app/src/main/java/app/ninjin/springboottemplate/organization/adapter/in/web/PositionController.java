package app.ninjin.springboottemplate.organization.adapter.in.web;

import app.ninjin.springboottemplate.organization.application.port.in.PositionUseCase;
import app.ninjin.springboottemplate.organization.domain.PositionNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 役職管理画面のコントローラー。 */
@Controller
@RequestMapping("/positions")
public class PositionController {

  private final PositionUseCase positionUseCase;

  PositionController(PositionUseCase positionUseCase) {
    this.positionUseCase = positionUseCase;
  }

  @GetMapping
  String index(Model model) {
    model.addAttribute("positions", positionUseCase.findAll());
    model.addAttribute("activeMenu", "positions");
    return "positions";
  }

  @PostMapping
  String create(
      @RequestParam String name, @RequestParam int level, RedirectAttributes redirectAttributes) {
    positionUseCase.create(name, level);
    redirectAttributes.addFlashAttribute("success", "役職「" + name + "」を作成しました");
    return "redirect:/positions";
  }

  @PostMapping("/{id}/edit")
  String update(
      @PathVariable Long id,
      @RequestParam String name,
      @RequestParam int level,
      RedirectAttributes redirectAttributes) {
    try {
      positionUseCase.update(id, name, level);
      redirectAttributes.addFlashAttribute("success", "役職「" + name + "」を更新しました");
    } catch (PositionNotFoundException e) {
      redirectAttributes.addFlashAttribute("error", e.getMessage());
    }
    return "redirect:/positions";
  }

  @PostMapping("/{id}/delete")
  String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      positionUseCase.delete(id);
      redirectAttributes.addFlashAttribute("success", "役職を削除しました");
    } catch (PositionNotFoundException e) {
      redirectAttributes.addFlashAttribute("error", e.getMessage());
    }
    return "redirect:/positions";
  }
}
