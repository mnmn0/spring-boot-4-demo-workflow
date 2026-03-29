package app.ninjin.springboottemplate.application.application.port.out;

import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import java.util.List;
import java.util.Optional;

/** 承認ルートおよびステップの永続化を担う出力ポート。 */
public interface ApprovalRouteRepository {

  Long insertRoute(Long applicationId);

  Long insertStep(
      Long approvalRouteId,
      int stepOrder,
      Long assigneeId,
      ApprovalStepType approvalType,
      ApprovalStepStatus status);

  Optional<ApprovalRoute> findRouteByApplicationId(Long applicationId);

  List<ApprovalStep> findStepsByRouteId(Long approvalRouteId);
}
