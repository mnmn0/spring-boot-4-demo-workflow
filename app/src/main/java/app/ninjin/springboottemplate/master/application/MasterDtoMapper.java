package app.ninjin.springboottemplate.master.application;

import app.ninjin.springboottemplate.master.application.port.in.dto.applicationtype.ApplicationTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FieldOptionDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FieldTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FormFieldDefinitionDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.ApprovalTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.RouteTemplateDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.RouteTemplateStepDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.StepConditionDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.StepTypeDto;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApprovalType;
import app.ninjin.springboottemplate.master.domain.FieldOption;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.RouteTemplate;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStep;
import app.ninjin.springboottemplate.master.domain.StepCondition;
import app.ninjin.springboottemplate.master.domain.StepType;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** {@code master} モジュールのドメイン型と公開 DTO との相互変換ユーティリティ。 */
final class MasterDtoMapper {

  private MasterDtoMapper() {}

  static ApplicationTypeDto toDto(ApplicationType applicationType) {
    return new ApplicationTypeDto(
        applicationType.id(),
        applicationType.name(),
        applicationType.description(),
        applicationType.enabled(),
        applicationType.createdAt(),
        applicationType.updatedAt());
  }

  static List<ApplicationTypeDto> toApplicationTypeDtoList(List<ApplicationType> applicationTypes) {
    return applicationTypes.stream().map(MasterDtoMapper::toDto).toList();
  }

  static FieldTypeDto toDto(FieldType fieldType) {
    return FieldTypeDto.valueOf(fieldType.name());
  }

  static FieldType toDomain(FieldTypeDto fieldTypeDto) {
    return FieldType.valueOf(fieldTypeDto.name());
  }

  static FieldOptionDto toDto(FieldOption option) {
    return new FieldOptionDto(option.value(), option.label());
  }

  static FieldOption toDomain(FieldOptionDto optionDto) {
    return new FieldOption(optionDto.value(), optionDto.label());
  }

  static List<FieldOptionDto> toFieldOptionDtoList(List<FieldOption> options) {
    return options.stream().map(MasterDtoMapper::toDto).toList();
  }

  static List<FieldOption> toFieldOptionDomainList(List<FieldOptionDto> options) {
    return options.stream().map(MasterDtoMapper::toDomain).toList();
  }

  static FormFieldDefinitionDto toDto(FormFieldDefinition field) {
    return new FormFieldDefinitionDto(
        field.id(),
        field.applicationTypeId(),
        field.fieldOrder(),
        field.fieldName(),
        field.label(),
        toDto(field.fieldType()),
        field.required(),
        toFieldOptionDtoList(field.options()),
        field.usedForCondition(),
        field.deleted(),
        field.createdAt(),
        field.updatedAt());
  }

  static List<FormFieldDefinitionDto> toFormFieldDefinitionDtoList(
      List<FormFieldDefinition> fields) {
    return fields.stream().map(MasterDtoMapper::toDto).toList();
  }

  static StepTypeDto toDto(StepType stepType) {
    return StepTypeDto.valueOf(stepType.name());
  }

  static StepType toDomain(StepTypeDto stepTypeDto) {
    return StepType.valueOf(stepTypeDto.name());
  }

  static ApprovalTypeDto toDto(ApprovalType approvalType) {
    return ApprovalTypeDto.valueOf(approvalType.name());
  }

  static ApprovalType toDomain(ApprovalTypeDto approvalTypeDto) {
    return ApprovalType.valueOf(approvalTypeDto.name());
  }

  static @Nullable StepConditionDto toDto(@Nullable StepCondition condition) {
    if (condition == null) {
      return null;
    }
    return new StepConditionDto(condition.fieldName(), condition.operator(), condition.value());
  }

  static RouteTemplateDto toDto(RouteTemplate template) {
    return new RouteTemplateDto(
        template.id(), template.applicationTypeId(), template.createdAt(), template.updatedAt());
  }

  static RouteTemplateStepDto toDto(RouteTemplateStep step) {
    return new RouteTemplateStepDto(
        step.id(),
        step.routeTemplateId(),
        step.stepOrder(),
        toDto(step.stepType()),
        toDto(step.approvalType()),
        step.assigneeUserId(),
        step.assigneePositionId(),
        toDto(step.condition()),
        step.createdAt(),
        step.updatedAt());
  }

  static List<RouteTemplateStepDto> toRouteTemplateStepDtoList(List<RouteTemplateStep> steps) {
    return steps.stream().map(MasterDtoMapper::toDto).toList();
  }
}
