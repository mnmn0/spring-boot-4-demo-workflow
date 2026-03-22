package app.ninjin.springboottemplate.organization.application.port.in;

import app.ninjin.springboottemplate.organization.domain.Department;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

public interface DepartmentUseCase {

  List<Department> findAll();

  Optional<Department> findById(Long id);

  Department create(String name, @Nullable Long parentDepartmentId);

  Department update(Long id, String name, @Nullable Long parentDepartmentId);

  void delete(Long id);

  List<DepartmentTreeNode> getTree();

  List<Department> getAncestors(Long id);
}
