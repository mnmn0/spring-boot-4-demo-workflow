package app.ninjin.springboottemplate.master.application;

import app.ninjin.springboottemplate.master.application.port.in.RouteTemplateUseCase;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.application.port.out.FormFieldDefinitionRepository;
import app.ninjin.springboottemplate.master.application.port.out.PositionReferenceRepository;
import app.ninjin.springboottemplate.master.application.port.out.RouteTemplateRepository;
import app.ninjin.springboottemplate.master.application.port.out.UserReferenceRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import app.ninjin.springboottemplate.master.domain.ApprovalType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.InvalidConditionFieldException;
import app.ninjin.springboottemplate.master.domain.RouteTemplate;
import app.ninjin.springboottemplate.master.domain.RouteTemplateAlreadyExistsException;
import app.ninjin.springboottemplate.master.domain.RouteTemplateNotFoundException;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStep;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStepLimitExceededException;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStepNotFoundException;
import app.ninjin.springboottemplate.master.domain.StepCondition;
import app.ninjin.springboottemplate.master.domain.StepType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/** ルートテンプレートに関するユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class RouteTemplateApplicationService implements RouteTemplateUseCase {

  private static final int MAX_STEPS = 20;
  private static final Set<String> VALID_OPERATORS = Set.of("==", "!=", ">", ">=", "<", "<=");

  private final RouteTemplateRepository routeTemplateRepository;
  private final ApplicationTypeRepository applicationTypeRepository;
  private final FormFieldDefinitionRepository formFieldDefinitionRepository;
  private final UserReferenceRepository userReferenceRepository;
  private final PositionReferenceRepository positionReferenceRepository;
  private final JsonMapper jsonMapper;

  @Override
  @Transactional(readOnly = true)
  public RouteTemplateIndexData loadIndexData(Long applicationTypeId) {
    ApplicationType applicationType =
        applicationTypeRepository
            .findById(applicationTypeId)
            .orElseThrow(() -> new ApplicationTypeNotFoundException(applicationTypeId));

    @Nullable RouteTemplate routeTemplate =
        routeTemplateRepository.findByApplicationTypeId(applicationTypeId).orElse(null);

    List<RouteTemplateStep> steps =
        routeTemplate != null
            ? routeTemplateRepository.findStepsByRouteTemplateId(routeTemplate.id())
            : List.of();

    List<FormFieldDefinition> conditionFields =
        formFieldDefinitionRepository.findByApplicationTypeId(applicationTypeId).stream()
            .filter(FormFieldDefinition::usedForCondition)
            .toList();

    Map<Long, String> userNameMap = new HashMap<>();
    Map<Long, String> positionNameMap = new HashMap<>();
    Map<Long, String> conditionJsonMap = new HashMap<>();
    for (RouteTemplateStep step : steps) {
      if (step.assigneeUserId() != null) {
        userReferenceRepository
            .findNameById(step.assigneeUserId())
            .ifPresent(name -> userNameMap.put(step.assigneeUserId(), name));
      }
      if (step.assigneePositionId() != null) {
        positionReferenceRepository
            .findNameById(step.assigneePositionId())
            .ifPresent(name -> positionNameMap.put(step.assigneePositionId(), name));
      }
      if (step.condition() != null) {
        conditionJsonMap.put(step.id(), jsonMapper.writeValueAsString(step.condition()));
      }
    }

    return new RouteTemplateIndexData(
        applicationType,
        routeTemplate,
        steps,
        conditionFields,
        conditionJsonMap,
        userNameMap,
        positionNameMap,
        userReferenceRepository.findAllEnabled(),
        positionReferenceRepository.findAll());
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<RouteTemplate> findByApplicationTypeId(Long applicationTypeId) {
    return routeTemplateRepository.findByApplicationTypeId(applicationTypeId);
  }

  @Override
  @Transactional(readOnly = true)
  public List<RouteTemplateStep> findStepsByRouteTemplateId(Long routeTemplateId) {
    return routeTemplateRepository.findStepsByRouteTemplateId(routeTemplateId);
  }

  @Override
  public RouteTemplate create(Long applicationTypeId) {
    var applicationType =
        applicationTypeRepository
            .findById(applicationTypeId)
            .orElseThrow(() -> new ApplicationTypeNotFoundException(applicationTypeId));

    if (routeTemplateRepository.existsByApplicationTypeId(applicationType.id())) {
      throw new RouteTemplateAlreadyExistsException(applicationType.id());
    }

    try {
      routeTemplateRepository.insert(applicationType.id());
      return routeTemplateRepository
          .findByApplicationTypeId(applicationType.id())
          .orElseThrow(() -> new RouteTemplateNotFoundException(applicationType.id()));
    } catch (DuplicateKeyException e) {
      throw new RouteTemplateAlreadyExistsException(applicationType.id());
    }
  }

  @Override
  public RouteTemplateStep addStep(
      Long applicationTypeId,
      StepType stepType,
      ApprovalType approvalType,
      @Nullable Long assigneeUserId,
      @Nullable Long assigneePositionId,
      @Nullable String conditionJson) {
    RouteTemplate template =
        routeTemplateRepository
            .findByApplicationTypeId(applicationTypeId)
            .orElseThrow(() -> new RouteTemplateNotFoundException(applicationTypeId));

    int currentCount = routeTemplateRepository.countStepsByRouteTemplateId(template.id());
    if (currentCount >= MAX_STEPS) {
      throw new RouteTemplateStepLimitExceededException();
    }

    validateAssignee(stepType, assigneeUserId, assigneePositionId);
    String normalizedCondition = normalizeConditionJson(conditionJson);
    validateCondition(applicationTypeId, normalizedCondition);

    Long stepId =
        routeTemplateRepository.insertStep(
            template.id(),
            stepType,
            approvalType,
            assigneeUserId,
            assigneePositionId,
            normalizedCondition);
    return routeTemplateRepository
        .findStepById(stepId)
        .orElseThrow(() -> new RouteTemplateStepNotFoundException(stepId));
  }

  @Override
  public RouteTemplateStep updateStep(
      Long applicationTypeId,
      Long stepId,
      StepType stepType,
      ApprovalType approvalType,
      @Nullable Long assigneeUserId,
      @Nullable Long assigneePositionId,
      @Nullable String conditionJson) {
    RouteTemplateStep existing =
        routeTemplateRepository
            .findStepById(stepId)
            .orElseThrow(() -> new RouteTemplateStepNotFoundException(stepId));

    RouteTemplate template =
        routeTemplateRepository
            .findByApplicationTypeId(applicationTypeId)
            .orElseThrow(() -> new RouteTemplateNotFoundException(applicationTypeId));
    if (!existing.routeTemplateId().equals(template.id())) {
      throw new RouteTemplateStepNotFoundException(stepId);
    }

    validateAssignee(stepType, assigneeUserId, assigneePositionId);
    String normalizedCondition = normalizeConditionJson(conditionJson);
    validateCondition(applicationTypeId, normalizedCondition);

    int affected =
        routeTemplateRepository.updateStep(
            stepId,
            stepType,
            approvalType,
            assigneeUserId,
            assigneePositionId,
            normalizedCondition);
    if (affected == 0) {
      throw new RouteTemplateStepNotFoundException(stepId);
    }
    return routeTemplateRepository
        .findStepById(stepId)
        .orElseThrow(() -> new RouteTemplateStepNotFoundException(stepId));
  }

  @Override
  public void deleteStep(Long stepId) {
    int affected = routeTemplateRepository.deleteStep(stepId);
    if (affected == 0) {
      throw new RouteTemplateStepNotFoundException(stepId);
    }
  }

  @Override
  public void reorderSteps(Long routeTemplateId, List<Long> orderedStepIds) {
    for (int i = 0; i < orderedStepIds.size(); i++) {
      routeTemplateRepository.updateStepOrder(orderedStepIds.get(i), routeTemplateId, i);
    }
  }

  private void validateAssignee(
      StepType stepType, @Nullable Long assigneeUserId, @Nullable Long assigneePositionId) {
    if (stepType == StepType.SPECIFIC_USER) {
      if (assigneeUserId == null) {
        throw new IllegalArgumentException("SPECIFIC_USER にはユーザー ID が必要です");
      }
      if (!userReferenceRepository.existsById(assigneeUserId)) {
        throw new IllegalArgumentException("指定されたユーザーが見つかりません: ID=" + assigneeUserId);
      }
    }
    if (stepType == StepType.SPECIFIC_ROLE) {
      if (assigneePositionId == null) {
        throw new IllegalArgumentException("SPECIFIC_ROLE には役職 ID が必要です");
      }
      if (!positionReferenceRepository.existsById(assigneePositionId)) {
        throw new IllegalArgumentException("指定された役職が見つかりません: ID=" + assigneePositionId);
      }
    }
  }

  private @Nullable String normalizeConditionJson(@Nullable String conditionJson) {
    if (conditionJson == null || conditionJson.isBlank()) {
      return null;
    }
    return conditionJson;
  }

  private void validateCondition(Long applicationTypeId, @Nullable String conditionJson) {
    if (conditionJson == null || conditionJson.isBlank()) {
      return;
    }
    StepCondition condition;
    try {
      condition = jsonMapper.readValue(conditionJson, StepCondition.class);
    } catch (JacksonException e) {
      throw new IllegalArgumentException("条件分岐のJSON形式が正しくありません", e);
    }
    if (!VALID_OPERATORS.contains(condition.operator())) {
      throw new IllegalArgumentException("無効な比較演算子です: " + condition.operator());
    }
    Set<String> conditionEnabledFields =
        formFieldDefinitionRepository.findByApplicationTypeId(applicationTypeId).stream()
            .filter(f -> f.usedForCondition())
            .map(f -> f.fieldName())
            .collect(Collectors.toSet());
    if (!conditionEnabledFields.contains(condition.fieldName())) {
      throw new InvalidConditionFieldException(condition.fieldName());
    }
  }
}
