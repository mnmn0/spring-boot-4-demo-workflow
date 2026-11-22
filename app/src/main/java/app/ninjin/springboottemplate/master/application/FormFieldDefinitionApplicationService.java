package app.ninjin.springboottemplate.master.application;

import app.ninjin.springboottemplate.master.application.port.in.FormFieldDefinitionUseCase;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FieldOptionDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FieldTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FormFieldDefinitionDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FormFieldIndexDataDto;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.application.port.out.FormFieldDefinitionRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import app.ninjin.springboottemplate.master.domain.FieldOption;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinitionNotFoundException;
import app.ninjin.springboottemplate.master.domain.FormFieldNameAlreadyExistsException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** フォームフィールド定義に関するユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class FormFieldDefinitionApplicationService implements FormFieldDefinitionUseCase {

  private final FormFieldDefinitionRepository formFieldDefinitionRepository;
  private final ApplicationTypeRepository applicationTypeRepository;
  private final JsonMapper jsonMapper;

  @Override
  @Transactional(readOnly = true)
  public FormFieldIndexDataDto loadIndexData(Long applicationTypeId) {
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

    return new FormFieldIndexDataDto(
        MasterDtoMapper.toDto(applicationType),
        MasterDtoMapper.toFormFieldDefinitionDtoList(formFields),
        optionsJsonMap);
  }

  @Override
  @Transactional(readOnly = true)
  public List<FormFieldDefinitionDto> findByApplicationTypeId(Long applicationTypeId) {
    return MasterDtoMapper.toFormFieldDefinitionDtoList(
        formFieldDefinitionRepository.findByApplicationTypeId(applicationTypeId));
  }

  @Override
  @Transactional(readOnly = true)
  public FormFieldDefinitionDto findById(Long id) {
    FormFieldDefinition field =
        formFieldDefinitionRepository
            .findById(id)
            .orElseThrow(() -> new FormFieldDefinitionNotFoundException(id));
    return MasterDtoMapper.toDto(field);
  }

  @Override
  public FormFieldDefinitionDto create(
      Long applicationTypeId,
      String fieldName,
      String label,
      FieldTypeDto fieldType,
      boolean required,
      List<FieldOptionDto> options,
      boolean usedForCondition) {
    ApplicationType applicationType =
        applicationTypeRepository
            .findById(applicationTypeId)
            .orElseThrow(() -> new ApplicationTypeNotFoundException(applicationTypeId));

    if (formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldName(
        applicationType.id(), fieldName)) {
      throw new FormFieldNameAlreadyExistsException(fieldName);
    }

    try {
      List<FieldOption> domainOptions = MasterDtoMapper.toFieldOptionDomainList(options);
      String optionsJson = serializeOptions(domainOptions);
      Long id =
          formFieldDefinitionRepository.insert(
              applicationType.id(),
              fieldName,
              label,
              MasterDtoMapper.toDomain(fieldType),
              required,
              optionsJson,
              usedForCondition);
      FormFieldDefinition created =
          formFieldDefinitionRepository
              .findById(id)
              .orElseThrow(() -> new FormFieldDefinitionNotFoundException(id));
      return MasterDtoMapper.toDto(created);
    } catch (DuplicateKeyException e) {
      throw new FormFieldNameAlreadyExistsException(fieldName);
    }
  }

  @Override
  public FormFieldDefinitionDto update(
      Long id,
      String fieldName,
      String label,
      FieldTypeDto fieldType,
      boolean required,
      List<FieldOptionDto> options,
      boolean usedForCondition) {
    FormFieldDefinition existing =
        formFieldDefinitionRepository
            .findById(id)
            .orElseThrow(() -> new FormFieldDefinitionNotFoundException(id));

    if (formFieldDefinitionRepository.existsByApplicationTypeIdAndFieldNameExcludingId(
        existing.applicationTypeId(), fieldName, id)) {
      throw new FormFieldNameAlreadyExistsException(fieldName);
    }

    try {
      List<FieldOption> domainOptions = MasterDtoMapper.toFieldOptionDomainList(options);
      String optionsJson = serializeOptions(domainOptions);
      int affected =
          formFieldDefinitionRepository.update(
              id,
              fieldName,
              label,
              MasterDtoMapper.toDomain(fieldType),
              required,
              optionsJson,
              usedForCondition);
      if (affected == 0) {
        throw new FormFieldDefinitionNotFoundException(id);
      }
      FormFieldDefinition updated =
          formFieldDefinitionRepository
              .findById(id)
              .orElseThrow(() -> new FormFieldDefinitionNotFoundException(id));
      return MasterDtoMapper.toDto(updated);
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
