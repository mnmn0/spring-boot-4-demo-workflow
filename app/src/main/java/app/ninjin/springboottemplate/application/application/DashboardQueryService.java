package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.ApplicationSummary;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalUseCase;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalUseCase.PendingApprovalSummary;
import app.ninjin.springboottemplate.application.application.port.in.DashboardQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.out.NotificationCountReferenceRepository;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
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
  private final ApprovalUseCase approvalUseCase;
  private final NotificationCountReferenceRepository notificationCountReferenceRepository;

  @Override
  public DashboardSummary getDashboardSummary(Long userId) {
    Map<ApplicationStatus, Long> countByStatus =
        applicationQueryUseCase.countByApplicantGroupedByStatus(userId);

    long totalApplicationCount = countByStatus.values().stream().mapToLong(Long::longValue).sum();

    ApprovalUseCase.PendingApprovalPage approvalPage =
        approvalUseCase.listPendingApprovals(userId, 1);
    ApprovalUseCase.PendingApprovalPage circulationPage =
        approvalUseCase.listPendingCirculations(userId, 1);

    long unreadCount = notificationCountReferenceRepository.countUnreadByUserId(userId);

    List<ApplicationSummary> recentApplications =
        applicationQueryUseCase.listRecentByApplicant(userId, RECENT_LIMIT);

    List<PendingApprovalSummary> recentApprovals =
        approvalPage.items().stream().limit(RECENT_LIMIT).toList();
    List<PendingApprovalSummary> recentCirculations =
        circulationPage.items().stream().limit(RECENT_LIMIT).toList();

    return new DashboardSummary(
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
