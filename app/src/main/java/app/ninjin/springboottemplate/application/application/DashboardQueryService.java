package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.DashboardQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationSummaryDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalPageDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalSummaryDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.dashboard.DashboardSummaryDto;
import app.ninjin.springboottemplate.application.application.port.out.NotificationCountReferenceRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ダッシュボードの参照系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DashboardQueryService implements DashboardQueryUseCase {

  private static final int RECENT_LIMIT = 5;

  private final ApplicationQueryUseCase applicationQueryUseCase;
  private final ApprovalQueryUseCase approvalQueryUseCase;
  private final NotificationCountReferenceRepository notificationCountReferenceRepository;

  @Override
  public DashboardSummaryDto getDashboardSummary(Long userId) {
    Map<ApplicationStatusDto, Long> countByStatus =
        applicationQueryUseCase.countByApplicantGroupedByStatus(userId);

    long totalApplicationCount = countByStatus.values().stream().mapToLong(Long::longValue).sum();

    PendingApprovalPageDto approvalPage = approvalQueryUseCase.listPendingApprovals(userId, 1);
    PendingApprovalPageDto circulationPage =
        approvalQueryUseCase.listPendingCirculations(userId, 1);

    long unreadCount = notificationCountReferenceRepository.countUnreadByUserId(userId);

    List<ApplicationSummaryDto> recentApplications =
        applicationQueryUseCase.listRecentByApplicant(userId, RECENT_LIMIT);

    List<PendingApprovalSummaryDto> recentApprovals =
        approvalPage.items().stream().limit(RECENT_LIMIT).toList();
    List<PendingApprovalSummaryDto> recentCirculations =
        circulationPage.items().stream().limit(RECENT_LIMIT).toList();

    return new DashboardSummaryDto(
        countByStatus,
        totalApplicationCount,
        approvalPage.totalCount(),
        circulationPage.totalCount(),
        unreadCount,
        recentApplications,
        recentApprovals,
        recentCirculations);
  }
}
