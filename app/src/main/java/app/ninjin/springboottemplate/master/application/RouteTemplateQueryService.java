package app.ninjin.springboottemplate.master.application;

import app.ninjin.springboottemplate.master.application.port.in.RouteTemplateQueryUseCase;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.application.port.out.FormFieldDefinitionRepository;
import app.ninjin.springboottemplate.master.application.port.out.PositionReferenceRepository;
import app.ninjin.springboottemplate.master.application.port.out.RouteTemplateRepository;
import app.ninjin.springboottemplate.master.application.port.out.UserReferenceRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import app.ninjin.springboottemplate.master.domain.ApprovalType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.RouteTemplate;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStep;
import app.ninjin.springboottemplate.master.domain.StepType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** ルートテンプレートの参照系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RouteTemplateQueryService implements RouteTemplateQueryUseCase {

  private final RouteTemplateRepository routeTemplateRepository;
  private final ApplicationTypeRepository applicationTypeRepository;
  private final FormFieldDefinitionRepository formFieldDefinitionRepository;
  private final UserReferenceRepository userReferenceRepository;
  private final PositionReferenceRepository positionReferenceRepository;
  private final JsonMapper jsonMapper;

  @Override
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
        positionReferenceRepository.findAll(),
        List.of(StepType.values()),
        List.of(ApprovalType.values()));
  }

  @Override
  public Optional<RouteTemplate> findByApplicationTypeId(Long applicationTypeId) {
    return routeTemplateRepository.findByApplicationTypeId(applicationTypeId);
  }

  @Override
  public List<RouteTemplateStep> findStepsByRouteTemplateId(Long routeTemplateId) {
    return routeTemplateRepository.findStepsByRouteTemplateId(routeTemplateId);
  }
}
