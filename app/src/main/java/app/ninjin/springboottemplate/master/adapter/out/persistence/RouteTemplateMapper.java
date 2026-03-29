package app.ninjin.springboottemplate.master.adapter.out.persistence;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** ルートテンプレート関連テーブルに対する MyBatis マッパーインターフェース。 */
@Mapper
interface RouteTemplateMapper {

  @Nullable RouteTemplateRow findByApplicationTypeId(
      @Param("applicationTypeId") Long applicationTypeId);

  boolean existsByApplicationTypeId(@Param("applicationTypeId") Long applicationTypeId);

  Long insertTemplate(@Param("applicationTypeId") Long applicationTypeId);

  List<RouteTemplateStepRow> findStepsByRouteTemplateId(
      @Param("routeTemplateId") Long routeTemplateId);

  @Nullable RouteTemplateStepRow findStepById(@Param("id") Long id);

  int countStepsByRouteTemplateId(@Param("routeTemplateId") Long routeTemplateId);

  Long insertStep(
      @Param("routeTemplateId") Long routeTemplateId,
      @Param("stepType") String stepType,
      @Param("approvalType") String approvalType,
      @Param("assigneeUserId") @Nullable Long assigneeUserId,
      @Param("assigneePositionId") @Nullable Long assigneePositionId,
      @Param("condition") @Nullable String condition);

  int updateStep(
      @Param("id") Long id,
      @Param("stepType") String stepType,
      @Param("approvalType") String approvalType,
      @Param("assigneeUserId") @Nullable Long assigneeUserId,
      @Param("assigneePositionId") @Nullable Long assigneePositionId,
      @Param("condition") @Nullable String condition);

  int deleteStep(@Param("id") Long id);

  int updateStepOrder(
      @Param("id") Long id,
      @Param("routeTemplateId") Long routeTemplateId,
      @Param("stepOrder") int stepOrder);
}
