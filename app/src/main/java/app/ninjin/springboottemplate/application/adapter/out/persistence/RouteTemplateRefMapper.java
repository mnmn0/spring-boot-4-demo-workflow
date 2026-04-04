package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.jspecify.annotations.NullUnmarked;
import org.jspecify.annotations.Nullable;

/** route_templates および route_template_steps テーブルの参照用 MyBatis マッパー。 */
@Mapper
interface RouteTemplateRefMapper {

  @Nullable Long findRouteTemplateIdByApplicationTypeId(Long applicationTypeId);

  List<RouteTemplateStepRefRow> findStepsByRouteTemplateId(Long routeTemplateId);

  /** ルートテンプレートステップの行マッピング用レコード。 */
  @NullUnmarked
  record RouteTemplateStepRefRow(
      Long id,
      int stepOrder,
      String stepType,
      String approvalType,
      Long assigneeUserId,
      Long assigneePositionId,
      String condition) {}
}
