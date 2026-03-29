package app.ninjin.springboottemplate.master.application.port.out;

import java.util.List;
import java.util.Optional;

/**
 * 役職参照のための出力ポート。master モジュールが positions テーブルを疎結合で参照するために使用する。
 *
 * <p>organization モジュールへの Java 依存を持たず、直接 DB を参照する実装を master モジュール内に持つ。
 */
public interface PositionReferenceRepository {

  /**
   * 指定された ID の役職が存在するか確認する。
   *
   * @param positionId 役職 ID
   * @return 存在する場合は true
   */
  boolean existsById(Long positionId);

  /**
   * 指定された ID の役職名を返す。
   *
   * @param positionId 役職 ID
   * @return 役職名（存在しない場合は空）
   */
  Optional<String> findNameById(Long positionId);

  /** 全役職の ID と名前のペアを返す（画面の選択肢表示用）。 */
  List<PositionReference> findAll();

  /**
   * 役職参照の表示用レコード。
   *
   * @param id 役職 ID
   * @param name 役職名
   */
  record PositionReference(Long id, String name) {}
}
