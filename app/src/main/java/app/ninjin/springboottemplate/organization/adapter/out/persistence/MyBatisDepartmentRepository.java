package app.ninjin.springboottemplate.organization.adapter.out.persistence;

import app.ninjin.springboottemplate.organization.application.port.out.DepartmentRepository;
import app.ninjin.springboottemplate.organization.domain.Department;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;

/** {@link DepartmentRepository} の MyBatis による実装。 */
@Repository
class MyBatisDepartmentRepository implements DepartmentRepository {

  private final DepartmentMapper mapper;

  MyBatisDepartmentRepository(DepartmentMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public List<Department> findAll() {
    return mapper.findAll();
  }

  @Override
  public Optional<Department> findById(Long id) {
    return Optional.ofNullable(mapper.findById(id));
  }

  @Override
  public List<Department> findDescendants(String pathPrefix) {
    return mapper.findByPathPrefix(pathPrefix);
  }

  @Override
  public List<Department> findByIds(List<Long> ids) {
    return mapper.findByIds(ids);
  }

  @Override
  public Long insert(String name, @Nullable Long parentDepartmentId, String path) {
    return mapper.insert(name, parentDepartmentId, path);
  }

  @Override
  public void update(Long id, String name, @Nullable Long parentDepartmentId, String path) {
    mapper.update(id, name, parentDepartmentId, path);
  }

  @Override
  public void updateDescendantPaths(String oldPrefix, String newPrefix) {
    mapper.updatePathPrefix(oldPrefix, newPrefix);
  }

  @Override
  public void delete(Long id) {
    mapper.delete(id);
  }

  @Override
  public boolean hasChildren(Long id) {
    return mapper.countChildren(id) > 0;
  }
}
