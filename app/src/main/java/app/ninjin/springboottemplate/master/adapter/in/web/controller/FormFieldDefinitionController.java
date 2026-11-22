package app.ninjin.springboottemplate.master.adapter.in.web.controller;

import app.ninjin.springboottemplate.master.adapter.in.web.command.CreateFormFieldCommand;
import app.ninjin.springboottemplate.master.adapter.in.web.command.ReorderFormFieldsCommand;
import app.ninjin.springboottemplate.master.adapter.in.web.command.UpdateFormFieldCommand;
import app.ninjin.springboottemplate.master.application.OptionsJsonParser;
import app.ninjin.springboottemplate.master.application.port.in.FormFieldDefinitionUseCase;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FieldOptionDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FieldTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FormFieldIndexDataDto;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException;
import app.ninjin.springboottemplate.master.domain.FormFieldNameAlreadyExistsException;
import jakarta.validation.Valid;
import java.util.List;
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

/** フォームフィールド定義管理画面のコントローラー。 */
@Controller
@RequestMapping("/application-types/{applicationTypeId}/form-fields")
@RequiredArgsConstructor
public class FormFieldDefinitionController {

  private final FormFieldDefinitionUseCase formFieldDefinitionUseCase;
  private final OptionsJsonParser optionsJsonParser;
  private final MessageSource messageSource;

  /**
   * フォームフィールド定義一覧ページを表示する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param model ビューモデル
   * @return ビュー名
   */
  @GetMapping
  String index(@PathVariable Long applicationTypeId, Model model) {
    FormFieldIndexDataDto data = formFieldDefinitionUseCase.loadIndexData(applicationTypeId);

    model.addAttribute("applicationType", data.applicationType());
    model.addAttribute("formFields", data.formFields());
    model.addAttribute("optionsJsonMap", data.optionsJsonMap());
    model.addAttribute("fieldTypes", FieldTypeDto.values());
    return "form-field-definitions";
  }

  /**
   * フォームフィールドを新規作成する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param command 作成コマンド
   * @param bindingResult バリデーション結果
   * @param redirectAttributes リダイレクト属性
   * @param locale ロケール
   * @return リダイレクト先
   */
  @PostMapping
  String create(
      @PathVariable Long applicationTypeId,
      @Valid CreateFormFieldCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/application-types/" + applicationTypeId + "/form-fields";
    }
    try {
      List<FieldOptionDto> options = optionsJsonParser.parse(command.optionsJson());
      formFieldDefinitionUseCase.create(
          applicationTypeId,
          command.fieldName(),
          command.label(),
          command.fieldType(),
          command.isRequired(),
          options,
          command.isUsedForCondition());
      redirectAttributes.addFlashAttribute(
          "success",
          messageSource.getMessage(
              "formFieldDefinition.created", new Object[] {command.label()}, locale));
    } catch (ApplicationTypeNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("applicationType.notFound", null, locale));
    } catch (FormFieldNameAlreadyExistsException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("formFieldDefinition.nameExists", null, locale));
    } catch (IllegalArgumentException e) {
      redirectAttributes.addFlashAttribute(
          "error",
          messageSource.getMessage("formFieldDefinition.invalidOptionsJson", null, locale));
    }
    return "redirect:/application-types/" + applicationTypeId + "/form-fields";
  }

  /**
   * フォームフィールドを更新する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param id フォームフィールド定義 ID
   * @param command 更新コマンド
   * @param bindingResult バリデーション結果
   * @param redirectAttributes リダイレクト属性
   * @param locale ロケール
   * @return リダイレクト先
   */
  @PostMapping("/{id}/edit")
  String update(
      @PathVariable Long applicationTypeId,
      @PathVariable Long id,
      @Valid UpdateFormFieldCommand command,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("validation.error", null, locale));
      return "redirect:/application-types/" + applicationTypeId + "/form-fields";
    }
    try {
      List<FieldOptionDto> options = optionsJsonParser.parse(command.optionsJson());
      formFieldDefinitionUseCase.update(
          id,
          command.fieldName(),
          command.label(),
          command.fieldType(),
          command.isRequired(),
          options,
          command.isUsedForCondition());
      redirectAttributes.addFlashAttribute(
          "success",
          messageSource.getMessage(
              "formFieldDefinition.updated", new Object[] {command.label()}, locale));
    } catch (FormFieldDefinitionNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("formFieldDefinition.notFound", null, locale));
    } catch (FormFieldNameAlreadyExistsException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("formFieldDefinition.nameExists", null, locale));
    } catch (IllegalArgumentException e) {
      redirectAttributes.addFlashAttribute(
          "error",
          messageSource.getMessage("formFieldDefinition.invalidOptionsJson", null, locale));
    }
    return "redirect:/application-types/" + applicationTypeId + "/form-fields";
  }

  /**
   * フォームフィールドを論理削除する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param id フォームフィールド定義 ID
   * @param redirectAttributes リダイレクト属性
   * @param locale ロケール
   * @return リダイレクト先
   */
  @PostMapping("/{id}/delete")
  String delete(
      @PathVariable Long applicationTypeId,
      @PathVariable Long id,
      RedirectAttributes redirectAttributes,
      Locale locale) {
    try {
      formFieldDefinitionUseCase.delete(id);
      redirectAttributes.addFlashAttribute(
          "success", messageSource.getMessage("formFieldDefinition.deleted", null, locale));
    } catch (FormFieldDefinitionNotFoundException e) {
      redirectAttributes.addFlashAttribute(
          "error", messageSource.getMessage("formFieldDefinition.notFound", null, locale));
    }
    return "redirect:/application-types/" + applicationTypeId + "/form-fields";
  }

  /**
   * フォームフィールドの並び順を更新する（AJAX）。
   *
   * @param applicationTypeId 申請種別 ID
   * @param command 並び替えコマンド
   * @return 200 OK
   */
  @PostMapping("/reorder")
  ResponseEntity<Void> reorder(
      @PathVariable Long applicationTypeId, @RequestBody @Valid ReorderFormFieldsCommand command) {
    formFieldDefinitionUseCase.reorder(applicationTypeId, command.orderedIds());
    return ResponseEntity.ok().build();
  }
}
