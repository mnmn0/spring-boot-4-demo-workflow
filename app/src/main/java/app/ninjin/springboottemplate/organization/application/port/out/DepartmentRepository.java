package app.ninjin.springboottemplate.organization.application.port.out;

import app.ninjin.springboottemplate.organization.domain.Department;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** 部署の永続化を担うリポジトリポート。 */
public interface DepartmentRepository {

  /** すべての部署を取得する。 */
  List<Department> findAll();

  /** 指定された ID の部署を取得する。 */
  Optional<Department> findById(Long id);

  /** 指定されたパスプレフィックスに一致する子孫部署を取得する。 */
  List<Department> findDescendants(String pathPrefix);

  /** 指定された ID リストに一致する部署を取得する。 */
  List<Department> findByIds(List<Long> ids);

  /** 新しい部署を挿入し、生成された ID を返す。 */
  Long insert(String name, @Nullable Long parentDepartmentId, String path);

  /** 部署の情報を更新する。 */
  void update(Long id, String name, @Nullable Long parentDepartmentId, String path);

  /** 子孫部署のパスを一括更新する。 */
  void updateDescendantPaths(String oldPrefix, String newPrefix);

  /** 指定された ID の部署を削除する。 */
  void delete(Long id);

  /** 指定された部署に子部署が存在するかを判定する。 */
  boolean hasChildren(Long id);
}
