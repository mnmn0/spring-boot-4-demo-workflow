package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.application.port.in.dto.dashboard.DashboardSummaryDto;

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
  DashboardSummaryDto getDashboardSummary(Long userId);
}
