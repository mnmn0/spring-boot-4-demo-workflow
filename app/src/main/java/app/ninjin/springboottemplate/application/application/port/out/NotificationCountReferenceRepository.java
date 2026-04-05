package app.ninjin.springboottemplate.application.application.port.out;

/**
 * 未読通知件数を参照するための出力ポート。
 *
 * <p>通知モジュールへの直接依存を避けるための参照リポジトリパターン。
 */
public interface NotificationCountReferenceRepository {

  /**
   * 指定ユーザーの未読通知件数を取得する。
   *
   * @param userId ユーザー ID
   * @return 未読件数
   */
  long countUnreadByUserId(Long userId);
}
