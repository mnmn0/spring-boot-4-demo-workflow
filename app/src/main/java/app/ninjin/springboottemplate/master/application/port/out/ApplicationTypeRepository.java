package app.ninjin.springboottemplate.master.application.port.out;

import app.ninjin.springboottemplate.master.domain.ApplicationType;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** 申請種別の永続化を担うリポジトリポート。 */
public interface ApplicationTypeRepository {

  /** すべての申請種別を取得する。 */
  List<ApplicationType> findAll();

  /** 有効な申請種別のみ取得する。 */
  List<ApplicationType> findAllEnabled();

  /** 指定された ID の申請種別を取得する。 */
  Optional<ApplicationType> findById(Long id);

  /** 新しい申請種別を挿入し、生成された ID を返す。 */
  Long insert(String name, @Nullable String description);

  /** 申請種別の情報を更新する。 */
  void update(Long id, String name, @Nullable String description);

  /** 申請種別の有効/無効を更新する。 */
  void updateEnabled(Long id, boolean enabled);
}
