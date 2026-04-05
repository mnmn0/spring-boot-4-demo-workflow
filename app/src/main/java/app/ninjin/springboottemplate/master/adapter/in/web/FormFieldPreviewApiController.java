package app.ninjin.springboottemplate.master.adapter.in.web;

import app.ninjin.springboottemplate.master.application.port.in.ApplicationTypeQueryUseCase;
import app.ninjin.springboottemplate.master.application.port.in.FormFieldDefinitionQueryUseCase;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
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

  private final FormFieldDefinitionQueryUseCase formFieldDefinitionQueryUseCase;
  private final ApplicationTypeQueryUseCase applicationTypeQueryUseCase;

  /**
   * フォーム定義をプレビュー形式で取得する。
   *
   * @param applicationTypeId 申請種別 ID
   * @return フォームフィールド定義のリスト（申請種別が存在しない場合は 404）
   */
  @GetMapping("/preview")
  ResponseEntity<List<FormFieldDefinition>> preview(@PathVariable Long applicationTypeId) {
    if (applicationTypeQueryUseCase.findById(applicationTypeId).isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    List<FormFieldDefinition> fields =
        formFieldDefinitionQueryUseCase.findByApplicationTypeId(applicationTypeId);
    return ResponseEntity.ok(fields);
  }
}
