package app.ninjin.springboottemplate.application.application.port.in.dto.applications;

import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalActionDisplayDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalRouteDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalStepDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalStepStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.forms.FormValueDisplayDto;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * 申請詳細を表す DTO。
 *
 * @param application 申請
 * @param applicationTypeName 申請種別名
 * @param applicantName 申請者名
 * @param formValues フォーム入力値の表示用リスト
 * @param approvalRoute 承認ルート（未提出の場合は null）
 * @param approvalSteps 承認ステップ一覧
 * @param stepAssigneeNames ステップ ID → 担当者名のマップ
 * @param approvalActions 承認操作履歴の表示用リスト
 */
public record ApplicationDetailDto(
    ApplicationDto application,
    String applicationTypeName,
    String applicantName,
    List<FormValueDisplayDto> formValues,
    @Nullable ApprovalRouteDto approvalRoute,
    List<ApprovalStepDto> approvalSteps,
    Map<Long, String> stepAssigneeNames,
    List<ApprovalActionDisplayDto> approvalActions) {

  public ApplicationDetailDto {
    formValues = List.copyOf(formValues);
    approvalSteps = List.copyOf(approvalSteps);
    stepAssigneeNames = Map.copyOf(stepAssigneeNames);
    approvalActions = List.copyOf(approvalActions);
  }

  /**
   * 指定ユーザーが現在のステップの承認者かどうかを判定する。
   *
   * @param currentUserId 現在のユーザー ID
   * @return 承認可能な場合 true
   */
  public boolean canApprove(Long currentUserId) {
    if (application.status() != ApplicationStatusDto.IN_PROGRESS) {
      return false;
    }
    return findCurrentStepFor(currentUserId).isPresent();
  }

  /**
   * 指定ユーザーが差し戻された申請を再申請できるかどうかを判定する。
   *
   * @param currentUserId 現在のユーザー ID
   * @return 再申請可能な場合 true
   */
  public boolean canResubmit(Long currentUserId) {
    return application.status() == ApplicationStatusDto.SENT_BACK
        && application.applicantId().equals(currentUserId);
  }

  /**
   * 指定ユーザーに対する現在のステップの承認種別名を取得する。
   *
   * @param currentUserId 現在のユーザー ID
   * @return 承認種別名（対象のステップが存在しない場合 null）
   */
  public @Nullable String currentStepType(Long currentUserId) {
    return findCurrentStepFor(currentUserId).map(s -> s.approvalType().name()).orElse(null);
  }

  /**
   * 指定ユーザーに対する現在のステップ順序を取得する。
   *
   * @param currentUserId 現在のユーザー ID
   * @return ステップ順序（対象のステップが存在しない場合 -1）
   */
  public int currentStepOrder(Long currentUserId) {
    return findCurrentStepFor(currentUserId).map(ApprovalStepDto::stepOrder).orElse(-1);
  }

  private Optional<ApprovalStepDto> findCurrentStepFor(Long userId) {
    return approvalSteps.stream()
        .filter(s -> s.status() == ApprovalStepStatusDto.CURRENT && s.assigneeId().equals(userId))
        .findFirst();
  }
}
