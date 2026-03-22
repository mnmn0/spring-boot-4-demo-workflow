package app.ninjin.springboottemplate.master.adapter.out.persistence;

import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;

/** {@link ApplicationTypeRepository} の MyBatis による実装。 */
@Repository
class MyBatisApplicationTypeRepository implements ApplicationTypeRepository {

  private final ApplicationTypeMapper mapper;

  MyBatisApplicationTypeRepository(ApplicationTypeMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public List<ApplicationType> findAll() {
    return mapper.findAll();
  }

  @Override
  public List<ApplicationType> findAllEnabled() {
    return mapper.findAllEnabled();
  }

  @Override
  public Optional<ApplicationType> findById(Long id) {
    return Optional.ofNullable(mapper.findById(id));
  }

  @Override
  public Long insert(String name, @Nullable String description) {
    return mapper.insert(name, description);
  }

  @Override
  public void update(Long id, String name, @Nullable String description) {
    mapper.update(id, name, description);
  }

  @Override
  public void updateEnabled(Long id, boolean enabled) {
    mapper.updateEnabled(id, enabled);
  }
}
