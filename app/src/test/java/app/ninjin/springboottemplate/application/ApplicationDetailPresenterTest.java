package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.ApplicationDetail;
import app.ninjin.springboottemplate.application.application.presenter.ApplicationDetailPresenter;
import app.ninjin.springboottemplate.application.application.presenter.ApplicationDetailPresenter.ApplicationDetailView;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import app.ninjin.springboottemplate.auth.AuthenticatedUserHolder;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("申請詳細プレゼンター")
class ApplicationDetailPresenterTest {

  @Mock AuthenticatedUserHolder authenticatedUserHolder;

  @InjectMocks ApplicationDetailPresenter presenter;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  @DisplayName("現在のユーザーが承認者のとき、canApprove=true のビューを返すこと")
  void builds_view_with_canApprove_true_when_assignee() {
    given(authenticatedUserHolder.getCurrentUserId()).willReturn(200L);
    var step =
        new ApprovalStep(
            50L, 10L, 0, 200L, ApprovalStepType.APPROVE, ApprovalStepStatus.CURRENT, NOW, NOW);
    var detail =
        new ApplicationDetail(
            inProgressApp(1L, 100L),
            "経費精算",
            "申請者",
            List.of(),
            new ApprovalRoute(10L, 1L, NOW),
            List.of(step),
            Map.of(50L, "承認者"));

    ApplicationDetailView view = presenter.toView(detail);

    assertThat(view.detail()).isEqualTo(detail);
    assertThat(view.canApprove()).isTrue();
    assertThat(view.canResubmit()).isFalse();
    assertThat(view.currentStepType()).isEqualTo("APPROVE");
    assertThat(view.currentStepOrder()).isEqualTo(0);
  }

  @Test
  @DisplayName("現在のユーザーが承認者でないとき、canApprove=false のビューを返すこと")
  void builds_view_with_canApprove_false_when_not_assignee() {
    given(authenticatedUserHolder.getCurrentUserId()).willReturn(999L);
    var step =
        new ApprovalStep(
            50L, 10L, 0, 200L, ApprovalStepType.APPROVE, ApprovalStepStatus.CURRENT, NOW, NOW);
    var detail =
        new ApplicationDetail(
            inProgressApp(1L, 100L),
            "経費精算",
            "申請者",
            List.of(),
            new ApprovalRoute(10L, 1L, NOW),
            List.of(step),
            Map.of(50L, "承認者"));

    ApplicationDetailView view = presenter.toView(detail);

    assertThat(view.canApprove()).isFalse();
    assertThat(view.currentStepType()).isNull();
    assertThat(view.currentStepOrder()).isEqualTo(-1);
  }

  @Test
  @DisplayName("差し戻し申請の申請者の場合、canResubmit=true のビューを返すこと")
  void builds_view_with_canResubmit_true_for_applicant_of_sent_back() {
    given(authenticatedUserHolder.getCurrentUserId()).willReturn(100L);
    var detail =
        new ApplicationDetail(
            sentBackApp(1L, 100L), "経費精算", "申請者", List.of(), null, List.of(), Map.of());

    ApplicationDetailView view = presenter.toView(detail);

    assertThat(view.canResubmit()).isTrue();
    assertThat(view.canApprove()).isFalse();
  }

  private Application inProgressApp(Long id, Long applicantId) {
    return new Application(id, 1L, applicantId, "テスト申請", ApplicationStatus.IN_PROGRESS, NOW, NOW);
  }

  private Application sentBackApp(Long id, Long applicantId) {
    return new Application(id, 1L, applicantId, "テスト申請", ApplicationStatus.SENT_BACK, NOW, NOW);
  }
}
