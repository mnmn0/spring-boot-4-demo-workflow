package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.ApplicationSummary;
import app.ninjin.springboottemplate.application.application.port.in.ApprovalUseCase.PendingApprovalSummary;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import java.util.List;
import java.util.Map;

/**
 * ダッシュボードの参照系ユースケースを定義するインターフェース。
 *
 * <p>申請サマリー・承認待ち・回覧待ち・未読通知を集約して返す。
 */
public interface DashboardQueryUseCase {

  /**
   * ダッシュボード表示用のサマリーデータを取得する。
   *
   * @param userId ユーザー ID
   * @return ダッシュボードサマリー
   */
  DashboardSummary getDashboardSummary(Long userId);

  /**
   * ダッシュボードサマリーを表す値オブジェクト。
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
  record DashboardSummary(
      Map<ApplicationStatus, Long> applicationCountByStatus,
      long totalApplicationCount,
      long pendingApprovalCount,
      long pendingCirculationCount,
      long unreadNotificationCount,
      List<ApplicationSummary> recentApplications,
      List<PendingApprovalSummary> recentPendingApprovals,
      List<PendingApprovalSummary> recentPendingCirculations) {}
}
