package app.ninjin.springboottemplate.master.adapter.in.web.controller;

import app.ninjin.springboottemplate.master.application.port.in.ApplicationTypeUseCase;
import app.ninjin.springboottemplate.master.application.port.in.FormFieldDefinitionUseCase;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FormFieldDefinitionDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** フォームフィールド定義のプレビュー API コントローラー。 */
@RestController
@RequestMapping("/api/application-types/{applicationTypeId}/form-fields")
@RequiredArgsConstructor
public class FormFieldPreviewApiController {

  private final FormFieldDefinitionUseCase formFieldDefinitionUseCase;
  private final ApplicationTypeUseCase applicationTypeUseCase;

  /**
   * フォーム定義をプレビュー形式で取得する。
   *
   * @param applicationTypeId 申請種別 ID
   * @return フォームフィールド定義のリスト（申請種別が存在しない場合は 404）
   */
  @GetMapping("/preview")
  ResponseEntity<List<FormFieldDefinitionDto>> preview(@PathVariable Long applicationTypeId) {
    if (applicationTypeUseCase.findById(applicationTypeId).isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    List<FormFieldDefinitionDto> fields =
        formFieldDefinitionUseCase.findByApplicationTypeId(applicationTypeId);
    return ResponseEntity.ok(fields);
  }
}
