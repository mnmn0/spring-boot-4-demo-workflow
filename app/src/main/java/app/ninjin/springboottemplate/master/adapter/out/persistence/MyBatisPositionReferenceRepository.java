package app.ninjin.springboottemplate.master.adapter.out.persistence;

import app.ninjin.springboottemplate.master.application.port.out.PositionReferenceRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** {@link PositionReferenceRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisPositionReferenceRepository implements PositionReferenceRepository {

  private final PositionReferenceMapper mapper;

  @Override
  public boolean existsById(Long positionId) {
    return mapper.existsById(positionId);
  }

  @Override
  public Optional<String> findNameById(Long positionId) {
    return Optional.ofNullable(mapper.findNameById(positionId));
  }

  @Override
  public List<PositionReference> findAll() {
    return mapper.findAll();
  }
}
