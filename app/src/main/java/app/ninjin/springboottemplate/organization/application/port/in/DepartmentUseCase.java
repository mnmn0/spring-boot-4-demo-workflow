package app.ninjin.springboottemplate.organization.application.port.in;

import app.ninjin.springboottemplate.organization.domain.Department;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** 部署に関するユースケースを定義するインターフェース。 */
public interface DepartmentUseCase {

  /** すべての部署を取得する。 */
  List<Department> findAll();

  /** 指定された ID の部署を取得する。 */
  Optional<Department> findById(Long id);

  /** 新しい部署を作成する。 */
  Department create(String name, @Nullable Long parentDepartmentId);

  /** 部署の情報を更新する。 */
  Department update(Long id, String name, @Nullable Long parentDepartmentId);

  /** 指定された ID の部署を削除する。 */
  void delete(Long id);

  /** 部署のツリー構造を取得する。 */
  List<DepartmentTreeNode> getTree();

  /** 指定された部署の祖先部署一覧を取得する。 */
  List<Department> getAncestors(Long id);
}
