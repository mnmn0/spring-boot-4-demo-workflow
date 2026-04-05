package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import app.ninjin.springboottemplate.application.application.ApprovalService;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalActionRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.application.port.out.ProxyApprovalRepository;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationNotApprovableException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotSentBackException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalActionType;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import app.ninjin.springboottemplate.application.domain.InvalidSendBackTargetException;
import app.ninjin.springboottemplate.application.domain.NotCurrentStepAssigneeException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class ApprovalServiceTest {

  @Mock ApplicationRepository applicationRepository;
  @Mock ApprovalRouteRepository approvalRouteRepository;
  @Mock ApprovalActionRepository approvalActionRepository;
  @Mock ApplicantReferenceRepository applicantReferenceRepository;
  @Mock FormFieldReferenceRepository formFieldReferenceRepository;
  @Mock ProxyApprovalRepository proxyApprovalRepository;
  @Mock ApplicationEventPublisher eventPublisher;

  @InjectMocks ApprovalService service;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private Application inProgressApp(Long id, Long applicantId) {
    return new Application(id, 1L, applicantId, "テスト申請", ApplicationStatus.IN_PROGRESS, NOW, NOW);
  }

  private Application sentBackApp(Long id, Long applicantId) {
    return new Application(id, 1L, applicantId, "テスト申請", ApplicationStatus.SENT_BACK, NOW, NOW);
  }

  private ApprovalRoute route(Long id, Long applicationId) {
    return new ApprovalRoute(id, applicationId, NOW);
  }

  private ApprovalStep currentStep(Long id, Long routeId, int order, Long assigneeId) {
    return new ApprovalStep(
        id,
        routeId,
        order,
        assigneeId,
        ApprovalStepType.APPROVE,
        ApprovalStepStatus.CURRENT,
        NOW,
        NOW);
  }

  private ApprovalStep waitingStep(Long id, Long routeId, int order, Long assigneeId) {
    return new ApprovalStep(
        id,
        routeId,
        order,
        assigneeId,
        ApprovalStepType.APPROVE,
        ApprovalStepStatus.WAITING,
        NOW,
        NOW);
  }

  private ApprovalStep circulationStep(Long id, Long routeId, int order, Long assigneeId) {
    return new ApprovalStep(
        id,
        routeId,
        order,
        assigneeId,
        ApprovalStepType.CIRCULATION,
        ApprovalStepStatus.CURRENT,
        NOW,
        NOW);
  }

  @Nested
  @DisplayName("承認")
  class Approve {

    @Test
    @DisplayName("承認操作が正常に行われ、次のステップに進むこと")
    void approves_and_advances_to_next_step() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));
      given(approvalRouteRepository.findRouteByApplicationId(1L))
          .willReturn(Optional.of(route(10L, 1L)));
      given(approvalRouteRepository.findCurrentStepByRouteId(10L))
          .willReturn(Optional.of(currentStep(50L, 10L, 0, 200L)));
      given(approvalRouteRepository.findNextWaitingStep(10L, 0))
          .willReturn(Optional.of(waitingStep(51L, 10L, 1, 201L)));

      service.approve(1L, 200L, null, "承認します");

      then(approvalRouteRepository).should().updateStepStatus(50L, ApprovalStepStatus.APPROVED);
      then(approvalRouteRepository).should().updateStepStatus(51L, ApprovalStepStatus.CURRENT);
      then(approvalActionRepository)
          .should()
          .insert(50L, 200L, null, ApprovalActionType.APPROVE, "承認します", null);
    }

    @Test
    @DisplayName("最終ステップの承認で申請全体が承認されること")
    void approves_final_step_and_completes_application() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));
      given(approvalRouteRepository.findRouteByApplicationId(1L))
          .willReturn(Optional.of(route(10L, 1L)));
      given(approvalRouteRepository.findCurrentStepByRouteId(10L))
          .willReturn(Optional.of(currentStep(50L, 10L, 0, 200L)));
      given(approvalRouteRepository.findNextWaitingStep(10L, 0)).willReturn(Optional.empty());

      service.approve(1L, 200L, null, null);

      then(applicationRepository).should().updateStatus(1L, ApplicationStatus.APPROVED);
    }

    @Test
    @DisplayName("担当者でないユーザーが承認しようとすると例外がスローされること")
    void throws_when_not_assignee() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));
      given(approvalRouteRepository.findRouteByApplicationId(1L))
          .willReturn(Optional.of(route(10L, 1L)));
      given(approvalRouteRepository.findCurrentStepByRouteId(10L))
          .willReturn(Optional.of(currentStep(50L, 10L, 0, 200L)));

      assertThatThrownBy(() -> service.approve(1L, 999L, null, null))
          .isInstanceOf(NotCurrentStepAssigneeException.class);
    }

    @Test
    @DisplayName("IN_PROGRESS でない申請を承認しようとすると例外がスローされること")
    void throws_when_not_in_progress() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(sentBackApp(1L, 100L)));

      assertThatThrownBy(() -> service.approve(1L, 200L, null, null))
          .isInstanceOf(ApplicationNotApprovableException.class);
    }

    @Test
    @DisplayName("申請が見つからない場合、例外がスローされること")
    void throws_when_application_not_found() {
      given(applicationRepository.findById(99L)).willReturn(Optional.empty());

      assertThatThrownBy(() -> service.approve(99L, 200L, null, null))
          .isInstanceOf(ApplicationNotFoundException.class);
    }
  }

  @Nested
  @DisplayName("却下")
  class Reject {

    @Test
    @DisplayName("却下操作が正常に行われ、申請全体が却下されること")
    void rejects_step_and_application() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));
      given(approvalRouteRepository.findRouteByApplicationId(1L))
          .willReturn(Optional.of(route(10L, 1L)));
      given(approvalRouteRepository.findCurrentStepByRouteId(10L))
          .willReturn(Optional.of(currentStep(50L, 10L, 0, 200L)));

      service.reject(1L, 200L, null, "却下理由");

      then(approvalRouteRepository).should().updateStepStatus(50L, ApprovalStepStatus.REJECTED);
      then(applicationRepository).should().updateStatus(1L, ApplicationStatus.REJECTED);
      then(approvalActionRepository)
          .should()
          .insert(50L, 200L, null, ApprovalActionType.REJECT, "却下理由", null);
    }
  }

  @Nested
  @DisplayName("差し戻し")
  class SendBack {

    @Test
    @DisplayName("承認者ステップへの差し戻しが正常に行われること")
    void sends_back_to_approver_step() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));
      given(approvalRouteRepository.findRouteByApplicationId(1L))
          .willReturn(Optional.of(route(10L, 1L)));
      given(approvalRouteRepository.findCurrentStepByRouteId(10L))
          .willReturn(Optional.of(currentStep(50L, 10L, 2, 202L)));
      given(approvalRouteRepository.findStepByRouteIdAndOrder(10L, 1))
          .willReturn(
              Optional.of(
                  new ApprovalStep(
                      49L,
                      10L,
                      1,
                      201L,
                      ApprovalStepType.APPROVE,
                      ApprovalStepStatus.APPROVED,
                      NOW,
                      NOW)));

      service.sendBack(1L, 202L, null, 1, "修正してください");

      then(approvalRouteRepository).should().updateStepStatus(50L, ApprovalStepStatus.SENT_BACK);
      then(approvalRouteRepository)
          .should()
          .updateStepsStatusBetween(10L, 2, 2, ApprovalStepStatus.WAITING);
      then(approvalRouteRepository).should().updateStepStatus(49L, ApprovalStepStatus.CURRENT);
      then(approvalActionRepository)
          .should()
          .insert(50L, 202L, null, ApprovalActionType.SEND_BACK, "修正してください", 1);
    }

    @Test
    @DisplayName("申請者への差し戻しで申請ステータスが SENT_BACK になること")
    void sends_back_to_applicant() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));
      given(approvalRouteRepository.findRouteByApplicationId(1L))
          .willReturn(Optional.of(route(10L, 1L)));
      given(approvalRouteRepository.findCurrentStepByRouteId(10L))
          .willReturn(Optional.of(currentStep(50L, 10L, 1, 201L)));

      service.sendBack(1L, 201L, null, -1, "申請内容を修正してください");

      then(approvalRouteRepository)
          .should()
          .updateStepsStatusBetween(eq(10L), eq(0), anyInt(), eq(ApprovalStepStatus.WAITING));
      then(approvalRouteRepository).should().updateStepStatus(50L, ApprovalStepStatus.SENT_BACK);
      then(applicationRepository).should().updateStatus(1L, ApplicationStatus.SENT_BACK);
      then(approvalActionRepository)
          .should()
          .insert(50L, 201L, null, ApprovalActionType.SEND_BACK, "申請内容を修正してください", -1);
    }

    @Test
    @DisplayName("存在しないステップへの差し戻しで例外がスローされること")
    void throws_when_invalid_target() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));
      given(approvalRouteRepository.findRouteByApplicationId(1L))
          .willReturn(Optional.of(route(10L, 1L)));
      given(approvalRouteRepository.findCurrentStepByRouteId(10L))
          .willReturn(Optional.of(currentStep(50L, 10L, 2, 202L)));
      given(approvalRouteRepository.findStepByRouteIdAndOrder(10L, 99))
          .willReturn(Optional.empty());

      assertThatThrownBy(() -> service.sendBack(1L, 202L, null, 99, "修正"))
          .isInstanceOf(InvalidSendBackTargetException.class);
    }
  }

  @Nested
  @DisplayName("再申請")
  class Resubmit {

    @Test
    @DisplayName("差し戻された申請を再申請できること")
    void resubmits_sent_back_application() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(sentBackApp(1L, 100L)));
      given(approvalRouteRepository.findRouteByApplicationId(1L))
          .willReturn(Optional.of(route(10L, 1L)));
      given(approvalRouteRepository.findStepsByRouteId(10L))
          .willReturn(
              List.of(
                  new ApprovalStep(
                      50L,
                      10L,
                      0,
                      200L,
                      ApprovalStepType.APPROVE,
                      ApprovalStepStatus.SENT_BACK,
                      NOW,
                      NOW),
                  new ApprovalStep(
                      51L,
                      10L,
                      1,
                      201L,
                      ApprovalStepType.APPROVE,
                      ApprovalStepStatus.WAITING,
                      NOW,
                      NOW)));
      given(formFieldReferenceRepository.findByApplicationTypeId(1L))
          .willReturn(
              List.of(new FormFieldReference(10L, "field1", "フィールド1", "TEXT", false, null, false)));

      service.resubmit(1L, 100L, "修正タイトル", Map.of(10L, "修正値"));

      then(applicationRepository)
          .should()
          .updateTitleAndStatus(1L, "修正タイトル", ApplicationStatus.DRAFT);
      then(applicationRepository).should().upsertFormValue(1L, 10L, "修正値");
      then(approvalRouteRepository)
          .should()
          .updateStepsStatusBetween(eq(10L), eq(0), anyInt(), eq(ApprovalStepStatus.WAITING));
      then(approvalRouteRepository).should().updateStepStatus(50L, ApprovalStepStatus.CURRENT);
      then(applicationRepository).should().updateStatus(1L, ApplicationStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("差し戻し状態でない申請の再申請で例外がスローされること")
    void throws_when_not_sent_back() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));

      assertThatThrownBy(() -> service.resubmit(1L, 100L, "タイトル", Map.of()))
          .isInstanceOf(ApplicationNotSentBackException.class);
    }

    @Test
    @DisplayName("他人の申請を再申請しようとすると例外がスローされること")
    void throws_when_not_owner() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(sentBackApp(1L, 100L)));

      assertThatThrownBy(() -> service.resubmit(1L, 999L, "タイトル", Map.of()))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Nested
  @DisplayName("回覧確認")
  class Circulate {

    @Test
    @DisplayName("回覧確認が正常に行われ、次のステップに進むこと")
    void circulates_and_advances() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));
      given(approvalRouteRepository.findRouteByApplicationId(1L))
          .willReturn(Optional.of(route(10L, 1L)));
      given(approvalRouteRepository.findCurrentStepByRouteId(10L))
          .willReturn(Optional.of(circulationStep(50L, 10L, 0, 200L)));
      given(approvalRouteRepository.findNextWaitingStep(10L, 0))
          .willReturn(Optional.of(waitingStep(51L, 10L, 1, 201L)));

      service.circulate(1L, 200L, null);

      then(approvalRouteRepository).should().updateStepStatus(50L, ApprovalStepStatus.APPROVED);
      then(approvalRouteRepository).should().updateStepStatus(51L, ApprovalStepStatus.CURRENT);
      then(approvalActionRepository)
          .should()
          .insert(50L, 200L, null, ApprovalActionType.CIRCULATE, null, null);
    }
  }

  @Nested
  @DisplayName("承認待ち一覧")
  class ListPendingApprovals {

    @Test
    @DisplayName("承認待ち一覧をページネーション付きで取得できること")
    void returns_pending_approvals() {
      var row =
          new ApprovalRouteRepository.PendingApprovalRow(
              50L, 1L, "テスト申請", "経費精算", "申請者", 0, 200L, NOW);
      given(proxyApprovalRepository.findActiveByProxyUserId(eq(200L), any())).willReturn(List.of());
      given(
              approvalRouteRepository.findPendingApprovalsFiltered(
                  List.of(200L), ApprovalStepType.APPROVE, null, null, 0, 20))
          .willReturn(List.of(row));
      given(
              approvalRouteRepository.countPendingApprovalsFiltered(
                  List.of(200L), ApprovalStepType.APPROVE, null, null))
          .willReturn(1L);

      var result = service.listPendingApprovals(200L, 1);

      assertThat(result.items()).hasSize(1);
      assertThat(result.items().getFirst().applicationId()).isEqualTo(1L);
      assertThat(result.items().getFirst().isProxy()).isFalse();
    }
  }
}
