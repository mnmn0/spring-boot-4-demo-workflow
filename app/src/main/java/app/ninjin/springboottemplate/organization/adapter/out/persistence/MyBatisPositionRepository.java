package app.ninjin.springboottemplate.organization.adapter.out.persistence;

import app.ninjin.springboottemplate.organization.application.port.out.PositionRepository;
import app.ninjin.springboottemplate.organization.domain.Position;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** {@link PositionRepository} の MyBatis による実装。 */
@Repository
class MyBatisPositionRepository implements PositionRepository {

  private final PositionMapper mapper;

  MyBatisPositionRepository(PositionMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public List<Position> findAll() {
    return mapper.findAll();
  }

  @Override
  public Optional<Position> findById(Long id) {
    return Optional.ofNullable(mapper.findById(id));
  }

  @Override
  public Long insert(String name, int level) {
    return mapper.insert(name, level);
  }

  @Override
  public void update(Long id, String name, int level) {
    mapper.update(id, name, level);
  }

  @Override
  public void delete(Long id) {
    mapper.delete(id);
  }
}
