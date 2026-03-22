package app.ninjin.springboottemplate.organization.adapter.out.persistence;

import app.ninjin.springboottemplate.organization.domain.Department;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** 部署テーブルに対する MyBatis マッパーインターフェース。 */
@Mapper
interface DepartmentMapper {

  List<Department> findAll();

  @Nullable Department findById(Long id);

  List<Department> findByPathPrefix(@Param("pathPrefix") String pathPrefix);

  List<Department> findByIds(@Param("ids") List<Long> ids);

  Long insert(
      @Param("name") String name,
      @Param("parentDepartmentId") @Nullable Long parentDepartmentId,
      @Param("path") String path);

  void update(
      @Param("id") Long id,
      @Param("name") String name,
      @Param("parentDepartmentId") @Nullable Long parentDepartmentId,
      @Param("path") String path);

  void updatePathPrefix(@Param("oldPrefix") String oldPrefix, @Param("newPrefix") String newPrefix);

  void delete(Long id);

  int countChildren(Long id);
}
