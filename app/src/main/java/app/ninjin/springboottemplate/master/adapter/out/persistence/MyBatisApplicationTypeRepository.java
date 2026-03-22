package app.ninjin.springboottemplate.master.adapter.out.persistence;

import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;

/** {@link ApplicationTypeRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisApplicationTypeRepository implements ApplicationTypeRepository {

  private final ApplicationTypeMapper mapper;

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
  public boolean existsByName(String name) {
    return mapper.existsByName(name);
  }

  @Override
  public boolean existsByNameExcludingId(String name, Long id) {
    return mapper.existsByNameExcludingId(name, id);
  }

  @Override
  public Long insert(String name, @Nullable String description) {
    return mapper.insert(name, description);
  }

  @Override
  public int update(Long id, String name, @Nullable String description) {
    return mapper.update(id, name, description);
  }

  @Override
  public int updateEnabled(Long id, boolean enabled) {
    return mapper.updateEnabled(id, enabled);
  }
}
