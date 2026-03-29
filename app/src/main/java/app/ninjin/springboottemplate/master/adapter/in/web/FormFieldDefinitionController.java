package app.ninjin.springboottemplate.master.adapter.in.web;

import app.ninjin.springboottemplate.master.application.port.in.ApplicationTypeUseCase;
import app.ninjin.springboottemplate.master.application.port.in.FormFieldDefinitionUseCase;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import app.ninjin.springboottemplate.master.domain.FieldOption;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException;
import app.ninjin.springboottemplate.master.domain.FormFieldNameAlreadyExistsException;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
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
import tools.jackson.databind.json.JsonMapper;

/** フォームフィールド定義管理画面のコントローラー。 */
@Controller
@RequestMapping("/application-types/{applicationTypeId}/form-fields")
@RequiredArgsConstructor
public class FormFieldDefinitionController {

  private final FormFieldDefinitionUseCase formFieldDefinitionUseCase;
  private final ApplicationTypeUseCase applicationTypeUseCase;
  private final MessageSource messageSource;
  private final JsonMapper jsonMapper;

  /**
   * フォームフィールド定義一覧ページを表示する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param model ビューモデル
   * @return ビュー名
   */
  @GetMapping
  String index(@PathVariable Long applicationTypeId, Model model) {
    ApplicationType applicationType =
        applicationTypeUseCase
            .findById(applicationTypeId)
            .orElseThrow(() -> new ApplicationTypeNotFoundException(applicationTypeId));
    List<FormFieldDefinition> formFields =
        formFieldDefinitionUseCase.findByApplicationTypeId(applicationTypeId);
    Map<Long, String> optionsJsonMap = new HashMap<>();
    for (FormFieldDefinition field : formFields) {
      if (!field.options().isEmpty()) {
        optionsJsonMap.put(field.id(), jsonMapper.writeValueAsString(field.options()));
      }
    }
    model.addAttribute("applicationType", applicationType);
    model.addAttribute("formFields", formFields);
    model.addAttribute("optionsJsonMap", optionsJsonMap);
    model.addAttribute("fieldTypes", FieldType.values());
    model.addAttribute("activeMenu", "applicationTypes");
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
      List<FieldOption> options = parseOptions(command.optionsJson());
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
      List<FieldOption> options = parseOptions(command.optionsJson());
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

  private List<FieldOption> parseOptions(@Nullable String optionsJson) {
    if (optionsJson == null || optionsJson.isBlank()) {
      return List.of();
    }
    return jsonMapper.readValue(
        optionsJson,
        jsonMapper.getTypeFactory().constructCollectionType(List.class, FieldOption.class));
  }
}
