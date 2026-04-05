package app.ninjin.springboottemplate.master.adapter.in.web;

import app.ninjin.springboottemplate.master.application.port.in.RouteTemplateCommandUseCase;
import app.ninjin.springboottemplate.master.application.port.in.RouteTemplateQueryUseCase;
import app.ninjin.springboottemplate.master.application.port.in.RouteTemplateQueryUseCase.RouteTemplateIndexData;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import app.ninjin.springboottemplate.master.domain.InvalidConditionFieldException;
import app.ninjin.springboottemplate.master.domain.RouteTemplateAlreadyExistsException;
import app.ninjin.springboottemplate.master.domain.RouteTemplateNotFoundException;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStepLimitExceededException;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStepNotFoundException;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** ルートテンプレート管理画面のコントローラー。 */
@Controller
@RequestMapping("/application-types/{applicationTypeId}/route-template")
@RequiredArgsConstructor
public class RouteTemplateController {

  private final RouteTemplateQueryUseCase routeTemplateQueryUseCase;
  private final RouteTemplateCommandUseCase routeTemplateCommandUseCase;
  private final MessageSource messageSource;

  /**
   * ルートテンプレート管理ページを表示する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param model ビューモデル
   * @return ビュー名
   */
  @GetMapping
  String index(@PathVariable Long applicationTypeId, Model model) {
    RouteTemplateIndexData data = routeTemplateQueryUseCase.loadIndexData(applicationTypeId);

    model.addAttribute("view", data);
    return "route-template";
  }

  /**
   * ルートテンプレートを新規作成する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param redirectAttributes リダイレクト属性
   * @param locale ロケール
   * @return リダイレクト先
   */
  @PostMapping
  String create(
      @PathVariable Long applicationTypeId, RedirectAttributes redirectAttributes, Locale locale) {
    try {
      routeTemplateCommandUseCase.create(applicationTypeId);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("routeTemplate.created", null, locale));
    } catch (ApplicationTypeNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("applicationType.notFound", null, locale));
    } catch (RouteTemplateAlreadyExistsException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("routeTemplate.alreadyExists", null, locale));
    }
    return "redirect:/application-types/" + applicationTypeId + "/route-template";
  }

  /**
   * ステップを追加する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param command 作成コマンド
   * @param bindingResult バリデーション結果
   * @param redirectAttributes リダイレクト属性
   * @param locale ロケール
   * @return リダイレクト先
   */
  @PostMapping("/steps")
  String addStep(
      @PathVariable Long applicationTypeId,
      @Valid CreateRouteTemplateStepCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/application-types/" + applicationTypeId + "/route-template";
    }
    try {
      routeTemplateCommandUseCase.addStep(
          applicationTypeId,
          command.stepType(),
          command.approvalType(),
          command.assigneeUserId(),
          command.assigneePositionId(),
          command.conditionJson());
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("routeTemplate.step.added", null, locale));
    } catch (RouteTemplateNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("routeTemplate.notFound", null, locale));
    } catch (RouteTemplateStepLimitExceededException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("routeTemplate.step.limitExceeded", null, locale));
    } catch (InvalidConditionFieldException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("routeTemplate.step.conditionInvalid", null, locale));
    } catch (IllegalArgumentException e) {
      redirectAttributes.addFlashAttribute(
          "error",
          messageSource.getMessage("routeTemplate.step.invalidConditionJson", null, locale));
    }
    return "redirect:/application-types/" + applicationTypeId + "/route-template";
  }

  /**
   * ステップを更新する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param stepId ステップ ID
   * @param command 更新コマンド
   * @param bindingResult バリデーション結果
   * @param redirectAttributes リダイレクト属性
   * @param locale ロケール
   * @return リダイレクト先
   */
  @PostMapping("/steps/{stepId}/edit")
  String updateStep(
      @PathVariable Long applicationTypeId,
      @PathVariable Long stepId,
      @Valid UpdateRouteTemplateStepCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/application-types/" + applicationTypeId + "/route-template";
    }
    try {
      routeTemplateCommandUseCase.updateStep(
          applicationTypeId,
          stepId,
          command.stepType(),
          command.approvalType(),
          command.assigneeUserId(),
          command.assigneePositionId(),
          command.conditionJson());
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("routeTemplate.step.updated", null, locale));
    } catch (RouteTemplateStepNotFoundException | RouteTemplateNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("routeTemplate.step.notFound", null, locale));
    } catch (InvalidConditionFieldException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("routeTemplate.step.conditionInvalid", null, locale));
    } catch (IllegalArgumentException e) {
      redirectAttributes.addFlashAttribute(
          "error",
          messageSource.getMessage("routeTemplate.step.invalidConditionJson", null, locale));
    }
    return "redirect:/application-types/" + applicationTypeId + "/route-template";
  }

  /**
   * ステップを削除する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param stepId ステップ ID
   * @param redirectAttributes リダイレクト属性
   * @param locale ロケール
   * @return リダイレクト先
   */
  @PostMapping("/steps/{stepId}/delete")
  String deleteStep(
      @PathVariable Long applicationTypeId,
      @PathVariable Long stepId,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    try {
      routeTemplateCommandUseCase.deleteStep(stepId);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("routeTemplate.step.deleted", null, locale));
    } catch (RouteTemplateStepNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("routeTemplate.step.notFound", null, locale));
    }
    return "redirect:/application-types/" + applicationTypeId + "/route-template";
  }

  /**
   * ステップの並び順を更新する（AJAX）。
   *
   * @param applicationTypeId 申請種別 ID
   * @param command 並び替えコマンド
   * @return 200 OK
   */
  @PostMapping("/steps/reorder")
  ResponseEntity<Void> reorderSteps(
      @PathVariable Long applicationTypeId,
      @RequestBody @Valid ReorderRouteTemplateStepsCommand command) {
    routeTemplateCommandUseCase.reorderStepsByApplicationTypeId(
        applicationTypeId, command.orderedIds());
    return ResponseEntity.ok().build();
  }
}
