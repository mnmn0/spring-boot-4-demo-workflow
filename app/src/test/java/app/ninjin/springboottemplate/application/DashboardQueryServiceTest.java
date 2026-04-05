package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.application.application.DashboardQueryService;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.ApplicationSummary;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalUseCase.PendingApprovalPage;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalUseCase.PendingApprovalSummary;
import app.ninjin.springboottemplate.application.application.port.in.DashboardQueryUseCase.DashboardSummary;
import app.ninjin.springboottemplate.application.application.port.out.NotificationCountReferenceRepository;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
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
@DisplayName("ダッシュボードクエリサービス")
class DashboardQueryServiceTest {

  @Mock ApplicationQueryUseCase applicationQueryUseCase;
  @Mock ApprovalUseCase approvalUseCase;
  @Mock NotificationCountReferenceRepository notificationCountReferenceRepository;

  @InjectMocks DashboardQueryService service;

  private static final Long USER_ID = 1L;
  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  @DisplayName("ダッシュボードサマリーを正しく集約して返すこと")
  void returns_aggregated_dashboard_summary() {
    var countByStatus =
        Map.of(
            ApplicationStatus.DRAFT, 2L,
            ApplicationStatus.IN_PROGRESS, 3L,
            ApplicationStatus.APPROVED, 1L,
            ApplicationStatus.REJECTED, 0L,
            ApplicationStatus.SENT_BACK, 0L);
    given(applicationQueryUseCase.countByApplicantGroupedByStatus(USER_ID))
        .willReturn(countByStatus);

    var recentApp = new ApplicationSummary(10L, "テスト申請", "経費精算", ApplicationStatus.DRAFT, NOW);
    given(applicationQueryUseCase.listRecentByApplicant(USER_ID, 5)).willReturn(List.of(recentApp));

    var pendingApproval =
        new PendingApprovalSummary(50L, 10L, "テスト申請", "経費精算", "申請者太郎", 0, false, null, NOW);
    given(approvalUseCase.listPendingApprovals(USER_ID, 1))
        .willReturn(new PendingApprovalPage(List.of(pendingApproval), 1L, 1, 1));

    given(approvalUseCase.listPendingCirculations(USER_ID, 1))
        .willReturn(new PendingApprovalPage(List.of(), 0L, 1, 1));

    given(notificationCountReferenceRepository.countUnreadByUserId(USER_ID)).willReturn(5L);

    DashboardSummary result = service.getDashboardSummary(USER_ID);

    assertThat(result.totalApplicationCount()).isEqualTo(6L);
    assertThat(result.applicationCountByStatus().get(ApplicationStatus.DRAFT)).isEqualTo(2L);
    assertThat(result.pendingApprovalCount()).isEqualTo(1L);
    assertThat(result.pendingCirculationCount()).isEqualTo(0L);
    assertThat(result.unreadNotificationCount()).isEqualTo(5L);
    assertThat(result.recentApplications()).hasSize(1);
    assertThat(result.recentPendingApprovals()).hasSize(1);
    assertThat(result.recentPendingCirculations()).isEmpty();
  }

  @Test
  @DisplayName("データがない場合、ゼロ件のサマリーを返すこと")
  void returns_empty_summary_when_no_data() {
    var emptyCountByStatus =
        Map.of(
            ApplicationStatus.DRAFT, 0L,
            ApplicationStatus.IN_PROGRESS, 0L,
            ApplicationStatus.APPROVED, 0L,
            ApplicationStatus.REJECTED, 0L,
            ApplicationStatus.SENT_BACK, 0L);
    given(applicationQueryUseCase.countByApplicantGroupedByStatus(USER_ID))
        .willReturn(emptyCountByStatus);
    given(applicationQueryUseCase.listRecentByApplicant(USER_ID, 5)).willReturn(List.of());
    given(approvalUseCase.listPendingApprovals(USER_ID, 1))
        .willReturn(new PendingApprovalPage(List.of(), 0L, 1, 1));
    given(approvalUseCase.listPendingCirculations(USER_ID, 1))
        .willReturn(new PendingApprovalPage(List.of(), 0L, 1, 1));
    given(notificationCountReferenceRepository.countUnreadByUserId(USER_ID)).willReturn(0L);

    DashboardSummary result = service.getDashboardSummary(USER_ID);

    assertThat(result.totalApplicationCount()).isEqualTo(0L);
    assertThat(result.pendingApprovalCount()).isEqualTo(0L);
    assertThat(result.unreadNotificationCount()).isEqualTo(0L);
    assertThat(result.recentApplications()).isEmpty();
  }
}
