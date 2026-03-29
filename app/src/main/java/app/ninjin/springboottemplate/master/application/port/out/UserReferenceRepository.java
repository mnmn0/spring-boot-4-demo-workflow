package app.ninjin.springboottemplate.master.application.port.out;

import java.util.List;
import java.util.Optional;

/**
 * ユーザー参照のための出力ポート。master モジュールが user テーブルを疎結合で参照するために使用する。
 *
 * <p>user モジュールへの Java 依存を持たず、直接 DB を参照する実装を master モジュール内に持つ。
 */
public interface UserReferenceRepository {

  /**
   * 指定された ID のユーザーが存在するか確認する。
   *
   * @param userId ユーザー ID
   * @return 存在する場合は true
   */
  boolean existsById(Long userId);

  /**
   * 指定された ID のユーザーの表示名を返す。
   *
   * @param userId ユーザー ID
   * @return ユーザー名（存在しない場合は空）
   */
  Optional<String> findNameById(Long userId);

  /** 有効なユーザーの ID と名前のペアを全件返す（画面の選択肢表示用）。 */
  List<UserReference> findAllEnabled();

  /**
   * ユーザー参照の表示用レコード。
   *
   * @param id ユーザー ID
   * @param name ユーザー名
   */
  record UserReference(Long id, String name) {}
}
