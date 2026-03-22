package app.ninjin.springboottemplate.master.application.port.in;

import app.ninjin.springboottemplate.master.domain.ApplicationType;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** 申請種別に関するユースケースを定義するインターフェース。 */
public interface ApplicationTypeUseCase {

  /** すべての申請種別を取得する。 */
  List<ApplicationType> findAll();

  /** 有効な申請種別のみ取得する。 */
  List<ApplicationType> findAllEnabled();

  /** 指定された ID の申請種別を取得する。 */
  Optional<ApplicationType> findById(Long id);

  /** 新しい申請種別を作成する。 */
  ApplicationType create(String name, @Nullable String description);

  /** 申請種別の情報を更新する。 */
  ApplicationType update(Long id, String name, @Nullable String description);

  /** 申請種別の有効/無効を切り替える。 */
  ApplicationType toggleEnabled(Long id);
}
