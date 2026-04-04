package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.RouteTemplateReferenceRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** {@link RouteTemplateReferenceRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisRouteTemplateReferenceRepository implements RouteTemplateReferenceRepository {

  private final RouteTemplateRefMapper mapper;

  @Override
  public Optional<Long> findRouteTemplateIdByApplicationTypeId(Long applicationTypeId) {
    return Optional.ofNullable(mapper.findRouteTemplateIdByApplicationTypeId(applicationTypeId));
  }

  @Override
  public List<RouteTemplateStepReference> findStepsByRouteTemplateId(Long routeTemplateId) {
    return mapper.findStepsByRouteTemplateId(routeTemplateId).stream()
        .map(this::toStepReference)
        .toList();
  }

  private RouteTemplateStepReference toStepReference(
      RouteTemplateRefMapper.RouteTemplateStepRefRow row) {
    return new RouteTemplateStepReference(
        row.id(),
        row.stepOrder(),
        row.stepType(),
        row.approvalType(),
        row.assigneeUserId(),
        row.assigneePositionId(),
        row.condition());
  }
}
