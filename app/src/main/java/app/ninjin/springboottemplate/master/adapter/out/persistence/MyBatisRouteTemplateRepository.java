package app.ninjin.springboottemplate.master.adapter.out.persistence;

import app.ninjin.springboottemplate.master.application.port.out.RouteTemplateRepository;
import app.ninjin.springboottemplate.master.domain.ApprovalType;
import app.ninjin.springboottemplate.master.domain.RouteTemplate;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStep;
import app.ninjin.springboottemplate.master.domain.StepCondition;
import app.ninjin.springboottemplate.master.domain.StepType;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

/** {@link RouteTemplateRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisRouteTemplateRepository implements RouteTemplateRepository {

  private final RouteTemplateMapper mapper;
  private final JsonMapper jsonMapper;

  @Override
  public Optional<RouteTemplate> findByApplicationTypeId(Long applicationTypeId) {
    return Optional.ofNullable(mapper.findByApplicationTypeId(applicationTypeId))
        .map(this::toTemplate);
  }

  @Override
  public boolean existsByApplicationTypeId(Long applicationTypeId) {
    return mapper.existsByApplicationTypeId(applicationTypeId);
  }

  @Override
  public Long insert(Long applicationTypeId) {
    return mapper.insertTemplate(applicationTypeId);
  }

  @Override
  public List<RouteTemplateStep> findStepsByRouteTemplateId(Long routeTemplateId) {
    return mapper.findStepsByRouteTemplateId(routeTemplateId).stream().map(this::toStep).toList();
  }

  @Override
  public Optional<RouteTemplateStep> findStepById(Long id) {
    return Optional.ofNullable(mapper.findStepById(id)).map(this::toStep);
  }

  @Override
  public int countStepsByRouteTemplateId(Long routeTemplateId) {
    return mapper.countStepsByRouteTemplateId(routeTemplateId);
  }

  @Override
  public Long insertStep(
      Long routeTemplateId,
      StepType stepType,
      ApprovalType approvalType,
      @Nullable Long assigneeUserId,
      @Nullable Long assigneePositionId,
      @Nullable String conditionJson) {
    return mapper.insertStep(
        routeTemplateId,
        stepType.name(),
        approvalType.name(),
        assigneeUserId,
        assigneePositionId,
        conditionJson);
  }

  @Override
  public int updateStep(
      Long id,
      StepType stepType,
      ApprovalType approvalType,
      @Nullable Long assigneeUserId,
      @Nullable Long assigneePositionId,
      @Nullable String conditionJson) {
    return mapper.updateStep(
        id,
        stepType.name(),
        approvalType.name(),
        assigneeUserId,
        assigneePositionId,
        conditionJson);
  }

  @Override
  public int deleteStep(Long id) {
    return mapper.deleteStep(id);
  }

  @Override
  public int updateStepOrder(Long id, Long routeTemplateId, int stepOrder) {
    return mapper.updateStepOrder(id, routeTemplateId, stepOrder);
  }

  private RouteTemplate toTemplate(RouteTemplateRow row) {
    return new RouteTemplate(row.id(), row.applicationTypeId(), row.createdAt(), row.updatedAt());
  }

  private RouteTemplateStep toStep(RouteTemplateStepRow row) {
    StepCondition condition = parseCondition(row.condition());
    return new RouteTemplateStep(
        row.id(),
        row.routeTemplateId(),
        row.stepOrder(),
        StepType.valueOf(row.stepType()),
        ApprovalType.valueOf(row.approvalType()),
        row.assigneeUserId(),
        row.assigneePositionId(),
        condition,
        row.createdAt(),
        row.updatedAt());
  }

  private @Nullable StepCondition parseCondition(@Nullable String conditionJson) {
    if (conditionJson == null || conditionJson.isBlank()) {
      return null;
    }
    return jsonMapper.readValue(conditionJson, StepCondition.class);
  }
}
