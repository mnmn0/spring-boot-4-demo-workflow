package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** approval_routes および approval_steps テーブルへの MyBatis マッパー。 */
@Mapper
interface ApprovalRouteMapper {

  Long insertRoute(@Param("applicationId") Long applicationId);

  Long insertStep(
      @Param("approvalRouteId") Long approvalRouteId,
      @Param("stepOrder") int stepOrder,
      @Param("assigneeId") Long assigneeId,
      @Param("approvalType") String approvalType,
      @Param("status") String status);

  @Nullable ApprovalRouteRow findRouteByApplicationId(Long applicationId);

  List<ApprovalStepRow> findStepsByRouteId(Long approvalRouteId);
}
