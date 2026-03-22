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

  /** 指定された名前の申請種別が存在するか確認する。 */
  boolean existsByName(String name);

  /** 指定された ID を除き、同名の申請種別が存在するか確認する。 */
  boolean existsByNameExcludingId(String name, Long id);

  /** 新しい申請種別を挿入し、生成された ID を返す。 */
  Long insert(String name, @Nullable String description);

  /** 申請種別の情報を更新し、更新件数を返す。 */
  int update(Long id, String name, @Nullable String description);

  /** 申請種別の有効/無効を更新し、更新件数を返す。 */
  int updateEnabled(Long id, boolean enabled);
}
