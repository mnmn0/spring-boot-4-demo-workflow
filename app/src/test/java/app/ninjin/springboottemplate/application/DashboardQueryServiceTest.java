package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.application.application.DashboardQueryService;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationSummaryDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalPageDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalSummaryDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.dashboard.DashboardSummaryDto;
import app.ninjin.springboottemplate.application.application.port.out.NotificationCountReferenceRepository;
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
  @Mock ApprovalQueryUseCase approvalQueryUseCase;
  @Mock NotificationCountReferenceRepository notificationCountReferenceRepository;

  @InjectMocks DashboardQueryService service;

  private static final Long USER_ID = 1L;
  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  @DisplayName("ダッシュボードサマリーを正しく集約して返すこと")
  void returns_aggregated_dashboard_summary() {
    var countByStatus =
        Map.of(
            ApplicationStatusDto.DRAFT, 2L,
            ApplicationStatusDto.IN_PROGRESS, 3L,
            ApplicationStatusDto.APPROVED, 1L,
            ApplicationStatusDto.REJECTED, 0L,
            ApplicationStatusDto.SENT_BACK, 0L);
    given(applicationQueryUseCase.countByApplicantGroupedByStatus(USER_ID))
        .willReturn(countByStatus);

    var recentApp =
        new ApplicationSummaryDto(10L, "テスト申請", "経費精算", ApplicationStatusDto.DRAFT, NOW);
    given(applicationQueryUseCase.listRecentByApplicant(USER_ID, 5)).willReturn(List.of(recentApp));

    var pendingApproval =
        new PendingApprovalSummaryDto(50L, 10L, "テスト申請", "経費精算", "申請者太郎", 0, false, null, NOW);
    given(approvalQueryUseCase.listPendingApprovals(USER_ID, 1))
        .willReturn(new PendingApprovalPageDto(List.of(pendingApproval), 1L, 1, 1));

    given(approvalQueryUseCase.listPendingCirculations(USER_ID, 1))
        .willReturn(new PendingApprovalPageDto(List.of(), 0L, 1, 1));

    given(notificationCountReferenceRepository.countUnreadByUserId(USER_ID)).willReturn(5L);

    DashboardSummaryDto result = service.getDashboardSummary(USER_ID);

    assertThat(result.totalApplicationCount()).isEqualTo(6L);
    assertThat(result.applicationCountByStatus().get(ApplicationStatusDto.DRAFT)).isEqualTo(2L);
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
            ApplicationStatusDto.DRAFT, 0L,
            ApplicationStatusDto.IN_PROGRESS, 0L,
            ApplicationStatusDto.APPROVED, 0L,
            ApplicationStatusDto.REJECTED, 0L,
            ApplicationStatusDto.SENT_BACK, 0L);
    given(applicationQueryUseCase.countByApplicantGroupedByStatus(USER_ID))
        .willReturn(emptyCountByStatus);
    given(applicationQueryUseCase.listRecentByApplicant(USER_ID, 5)).willReturn(List.of());
    given(approvalQueryUseCase.listPendingApprovals(USER_ID, 1))
        .willReturn(new PendingApprovalPageDto(List.of(), 0L, 1, 1));
    given(approvalQueryUseCase.listPendingCirculations(USER_ID, 1))
        .willReturn(new PendingApprovalPageDto(List.of(), 0L, 1, 1));
    given(notificationCountReferenceRepository.countUnreadByUserId(USER_ID)).willReturn(0L);

    DashboardSummaryDto result = service.getDashboardSummary(USER_ID);

    assertThat(result.totalApplicationCount()).isEqualTo(0L);
    assertThat(result.pendingApprovalCount()).isEqualTo(0L);
    assertThat(result.unreadNotificationCount()).isEqualTo(0L);
    assertThat(result.recentApplications()).isEmpty();
  }
}
