package app.ninjin.springboottemplate.notification.application.port.out;

import java.util.Optional;

/** ユーザー情報の参照を担う出力ポート。notification モジュールが users テーブルを疎結合で参照する。 */
public interface NotificationUserReferenceRepository {

  /**
   * メールアドレスからユーザー ID を取得する（有効なユーザーのみ）。
   *
   * @param email メールアドレス
   * @return ユーザー ID（存在しない場合は空）
   */
  Optional<Long> findUserIdByEmail(String email);
}
