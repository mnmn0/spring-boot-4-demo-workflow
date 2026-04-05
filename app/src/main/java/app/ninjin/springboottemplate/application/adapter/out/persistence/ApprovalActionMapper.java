package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** approval_actions テーブルへの MyBatis マッパー。 */
@Mapper
interface ApprovalActionMapper {

  Long insert(
      @Param("approvalStepId") Long approvalStepId,
      @Param("actorUserId") Long actorUserId,
      @Param("proxyUserId") @Nullable Long proxyUserId,
      @Param("actionType") String actionType,
      @Param("comment") @Nullable String comment,
      @Param("sendBackToStepOrder") @Nullable Integer sendBackToStepOrder);

  List<ApprovalActionRow> findByApprovalStepId(@Param("approvalStepId") Long approvalStepId);

  List<ApprovalActionSummaryRow> findByApplicationId(@Param("applicationId") Long applicationId);
}
