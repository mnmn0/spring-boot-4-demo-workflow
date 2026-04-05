package app.ninjin.springboottemplate.application.application.port.in.dto.dashboard;

import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationSummaryDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalSummaryDto;
import java.util.List;
import java.util.Map;

/**
 * ダッシュボードサマリーを表す DTO。
 *
 * @param applicationCountByStatus ステータス別申請件数
 * @param totalApplicationCount 申請合計件数
 * @param pendingApprovalCount 承認待ち件数
 * @param pendingCirculationCount 回覧待ち件数
 * @param unreadNotificationCount 未読通知件数
 * @param recentApplications 直近の申請一覧
 * @param recentPendingApprovals 直近の承認待ち一覧
 * @param recentPendingCirculations 直近の回覧待ち一覧
 */
public record DashboardSummaryDto(
    Map<ApplicationStatusDto, Long> applicationCountByStatus,
    long totalApplicationCount,
    long pendingApprovalCount,
    long pendingCirculationCount,
    long unreadNotificationCount,
    List<ApplicationSummaryDto> recentApplications,
    List<PendingApprovalSummaryDto> recentPendingApprovals,
    List<PendingApprovalSummaryDto> recentPendingCirculations) {

  public DashboardSummaryDto {
    applicationCountByStatus = Map.copyOf(applicationCountByStatus);
    recentApplications = List.copyOf(recentApplications);
    recentPendingApprovals = List.copyOf(recentPendingApprovals);
    recentPendingCirculations = List.copyOf(recentPendingCirculations);
  }
}
