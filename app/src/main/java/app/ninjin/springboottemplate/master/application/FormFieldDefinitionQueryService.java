package app.ninjin.springboottemplate.master.application;

import app.ninjin.springboottemplate.master.application.port.in.FormFieldDefinitionQueryUseCase;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.application.port.out.FormFieldDefinitionRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** フォームフィールド定義の参照系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FormFieldDefinitionQueryService implements FormFieldDefinitionQueryUseCase {

  private final FormFieldDefinitionRepository formFieldDefinitionRepository;
  private final ApplicationTypeRepository applicationTypeRepository;
  private final JsonMapper jsonMapper;

  @Override
  public FormFieldIndexData loadIndexData(Long applicationTypeId) {
    ApplicationType applicationType =
        applicationTypeRepository
            .findById(applicationTypeId)
            .orElseThrow(() -> new ApplicationTypeNotFoundException(applicationTypeId));

    List<FormFieldDefinition> formFields =
        formFieldDefinitionRepository.findByApplicationTypeId(applicationTypeId);

    Map<Long, String> optionsJsonMap = new HashMap<>();
    for (FormFieldDefinition field : formFields) {
      if (!field.options().isEmpty()) {
        optionsJsonMap.put(field.id(), jsonMapper.writeValueAsString(field.options()));
      }
    }

    return new FormFieldIndexData(
        applicationType, formFields, optionsJsonMap, List.of(FieldType.values()));
  }

  @Override
  public List<FormFieldDefinition> findByApplicationTypeId(Long applicationTypeId) {
    return formFieldDefinitionRepository.findByApplicationTypeId(applicationTypeId);
  }

  @Override
  public FormFieldDefinition findById(Long id) {
    return formFieldDefinitionRepository
        .findById(id)
        .orElseThrow(() -> new FormFieldDefinitionNotFoundException(id));
  }
}
