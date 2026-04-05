package app.ninjin.springboottemplate.master.application;

import app.ninjin.springboottemplate.master.application.port.in.FormFieldDefinitionCommandUseCase;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.application.port.out.FormFieldDefinitionRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import app.ninjin.springboottemplate.master.domain.FieldOption;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException;
import app.ninjin.springboottemplate.master.domain.FormFieldNameAlreadyExistsException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** フォームフィールド定義の更新系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class FormFieldDefinitionCommandService implements FormFieldDefinitionCommandUseCase {

  private final FormFieldDefinitionRepository formFieldDefinitionRepository;
  private final ApplicationTypeRepository applicationTypeRepository;
  private final OptionsJsonParser optionsJsonParser;
  private final JsonMapper jsonMapper;

  @Override
  public FormFieldDefinition create(
      Long applicationTypeId,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      @Nullable String optionsJson,
      boolean usedForCondition) {
    var applicationType =
        applicationTypeRepository
            .findById(applicationTypeId)
            .orElseThrow(() -> new ApplicationTypeNotFoundException(applicationTypeId));

    if (formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldName(
        applicationType.id(), fieldName)) {
      throw new FormFieldNameAlreadyExistsException(fieldName);
    }

    List<FieldOption> options = optionsJsonParser.parse(optionsJson);
    try {
      String serializedOptions = serializeOptions(options);
      Long id =
          formFieldDefinitionRepository.insert(
              applicationType.id(),
              fieldName,
              label,
              fieldType,
              required,
              serializedOptions,
              usedForCondition);
      return formFieldDefinitionRepository
          .findById(id)
          .orElseThrow(() -> new FormFieldDefinitionNotFoundException(id));
    } catch (DuplicateKeyException e) {
      throw new FormFieldNameAlreadyExistsException(fieldName);
    }
  }

  @Override
  public FormFieldDefinition update(
      Long id,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      @Nullable String optionsJson,
      boolean usedForCondition) {
    FormFieldDefinition existing =
        formFieldDefinitionRepository
            .findById(id)
            .orElseThrow(() -> new FormFieldDefinitionNotFoundException(id));

    if (formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldNameExcludingId(
        existing.applicationTypeId(), fieldName, id)) {
      throw new FormFieldNameAlreadyExistsException(fieldName);
    }

    List<FieldOption> options = optionsJsonParser.parse(optionsJson);
    try {
      String serializedOptions = serializeOptions(options);
      int affected =
          formFieldDefinitionRepository.update(
              id, fieldName, label, fieldType, required, serializedOptions, usedForCondition);
      if (affected == 0) {
        throw new FormFieldDefinitionNotFoundException(id);
      }
      return formFieldDefinitionRepository
          .findById(id)
          .orElseThrow(() -> new FormFieldDefinitionNotFoundException(id));
    } catch (DuplicateKeyException e) {
      throw new FormFieldNameAlreadyExistsException(fieldName);
    }
  }

  @Override
  public void delete(Long id) {
    int affected = formFieldDefinitionRepository.softDelete(id);
    if (affected == 0) {
      throw new FormFieldDefinitionNotFoundException(id);
    }
  }

  @Override
  public void reorder(Long applicationTypeId, List<Long> orderedIds) {
    for (int i = 0; i < orderedIds.size(); i++) {
      formFieldDefinitionRepository.updateOrder(orderedIds.get(i), applicationTypeId, i);
    }
  }

  private @Nullable String serializeOptions(List<FieldOption> options) {
    if (options.isEmpty()) {
      return null;
    }
    return jsonMapper.writeValueAsString(options);
  }
}
