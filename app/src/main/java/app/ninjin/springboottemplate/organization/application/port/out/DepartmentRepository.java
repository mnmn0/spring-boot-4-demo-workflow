package app.ninjin.springboottemplate.organization.application.port.out;

import app.ninjin.springboottemplate.organization.domain.Department;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

public interface DepartmentRepository {

  List<Department> findAll();

  Optional<Department> findById(Long id);

  List<Department> findDescendants(String pathPrefix);

  List<Department> findByIds(List<Long> ids);

  Long insert(String name, @Nullable Long parentDepartmentId, String path);

  void update(Long id, String name, @Nullable Long parentDepartmentId, String path);

  void updateDescendantPaths(String oldPrefix, String newPrefix);

  void delete(Long id);

  boolean hasChildren(Long id);
}
