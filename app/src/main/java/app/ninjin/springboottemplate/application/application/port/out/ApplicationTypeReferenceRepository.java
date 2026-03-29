package app.ninjin.springboottemplate.application.application.port.out;

import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** 申請種別参照のための出力ポート。application モジュールが application_types テーブルを疎結合で参照するために使用する。 */
public interface ApplicationTypeReferenceRepository {

  /**
   * 指定された ID の申請種別を取得する。
   *
   * @param id 申請種別 ID
   * @return 申請種別参照（存在しない場合は空）
   */
  Optional<ApplicationTypeReference> findById(Long id);

  /**
   * 有効な申請種別を全件取得する（名前昇順）。
   *
   * @return 有効な申請種別参照のリスト
   */
  List<ApplicationTypeReference> findAllEnabled();

  /**
   * 申請種別参照レコード。
   *
   * @param id 申請種別 ID
   * @param name 申請種別名
   * @param description 説明
   * @param enabled 有効フラグ
   */
  record ApplicationTypeReference(
      Long id, String name, @Nullable String description, boolean enabled) {}
}
