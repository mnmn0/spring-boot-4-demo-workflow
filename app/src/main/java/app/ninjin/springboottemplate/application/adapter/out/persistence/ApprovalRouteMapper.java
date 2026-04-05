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

  int updateStepStatus(@Param("stepId") Long stepId, @Param("status") String status);

  int updateStepsStatusBetween(
      @Param("routeId") Long routeId,
      @Param("fromStepOrder") int fromStepOrder,
      @Param("toStepOrder") int toStepOrder,
      @Param("status") String status);

  @Nullable ApprovalStepRow findCurrentStepByRouteId(@Param("routeId") Long routeId);

  @Nullable ApprovalStepRow findStepByRouteIdAndOrder(
      @Param("routeId") Long routeId, @Param("stepOrder") int stepOrder);

  @Nullable ApprovalStepRow findNextWaitingStep(
      @Param("routeId") Long routeId, @Param("afterStepOrder") int afterStepOrder);

  List<PendingApprovalSummaryRow> findPendingApprovals(
      @Param("assigneeIds") List<Long> assigneeIds,
      @Param("approvalType") String approvalType,
      @Param("offset") int offset,
      @Param("limit") int limit);

  long countPendingApprovals(
      @Param("assigneeIds") List<Long> assigneeIds, @Param("approvalType") String approvalType);

  List<PendingApprovalSummaryRow> findPendingApprovalsFiltered(
      @Param("assigneeIds") List<Long> assigneeIds,
      @Param("approvalType") String approvalType,
      @Param("applicationTypeId") @Nullable Long applicationTypeId,
      @Param("applicantName") @Nullable String applicantName,
      @Param("offset") int offset,
      @Param("limit") int limit);

  long countPendingApprovalsFiltered(
      @Param("assigneeIds") List<Long> assigneeIds,
      @Param("approvalType") String approvalType,
      @Param("applicationTypeId") @Nullable Long applicationTypeId,
      @Param("applicantName") @Nullable String applicantName);
}
