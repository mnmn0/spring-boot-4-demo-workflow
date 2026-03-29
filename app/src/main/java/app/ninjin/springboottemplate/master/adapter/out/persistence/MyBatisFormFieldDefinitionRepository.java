package app.ninjin.springboottemplate.master.adapter.out.persistence;

import app.ninjin.springboottemplate.master.application.port.out.FormFieldDefinitionRepository;
import app.ninjin.springboottemplate.master.domain.FieldOption;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

/** {@link FormFieldDefinitionRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisFormFieldDefinitionRepository implements FormFieldDefinitionRepository {

  private final FormFieldDefinitionMapper mapper;
  private final JsonMapper jsonMapper;

  @Override
  public List<FormFieldDefinition> findByApplicationTypeId(Long applicationTypeId) {
    return mapper.findByApplicationTypeId(applicationTypeId).stream().map(this::toDomain).toList();
  }

  @Override
  public Optional<FormFieldDefinition> findById(Long id) {
    return Optional.ofNullable(mapper.findById(id)).map(this::toDomain);
  }

  @Override
  public boolean existsByApplicationTypeIdAndFieldName(Long applicationTypeId, String fieldName) {
    return mapper.existsByApplicationTypeIdAndFieldName(applicationTypeId, fieldName);
  }

  @Override
  public boolean existsByApplicationTypeIdAndFieldNameExcludingId(
      Long applicationTypeId, String fieldName, Long id) {
    return mapper.existsByApplicationTypeIdAndFieldNameExcludingId(
        applicationTypeId, fieldName, id);
  }

  @Override
  public Long insert(
      Long applicationTypeId,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      @Nullable String optionsJson,
      boolean usedForCondition) {
    return mapper.insert(
        applicationTypeId,
        fieldName,
        label,
        fieldType.name(),
        required,
        optionsJson,
        usedForCondition);
  }

  @Override
  public int update(
      Long id,
      String fieldName,
      String label,
      FieldType fieldType,
      boolean required,
      @Nullable String optionsJson,
      boolean usedForCondition) {
    return mapper.update(
        id, fieldName, label, fieldType.name(), required, optionsJson, usedForCondition);
  }

  @Override
  public int softDelete(Long id) {
    return mapper.softDelete(id);
  }

  @Override
  public int updateOrder(Long id, Long applicationTypeId, int fieldOrder) {
    return mapper.updateOrder(id, applicationTypeId, fieldOrder);
  }

  private FormFieldDefinition toDomain(FormFieldDefinitionRow row) {
    List<FieldOption> options = parseOptions(row.options());
    return new FormFieldDefinition(
        row.id(),
        row.applicationTypeId(),
        row.fieldOrder(),
        row.fieldName(),
        row.label(),
        FieldType.valueOf(row.fieldType()),
        row.required(),
        options,
        row.usedForCondition(),
        row.deleted(),
        row.createdAt(),
        row.updatedAt());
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
