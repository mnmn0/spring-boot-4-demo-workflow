package app.ninjin.springboottemplate.application.application.port.out;

import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** 申請種別参照のための出力ポート。application モジュールが application_types テーブルを疎結合で参照するために使用する。 */
public interface ApplicationTypeReferenceRepository {

  Optional<ApplicationTypeReference> findById(Long id);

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
