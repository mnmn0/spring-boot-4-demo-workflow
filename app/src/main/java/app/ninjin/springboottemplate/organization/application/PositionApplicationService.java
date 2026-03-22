package app.ninjin.springboottemplate.organization.application;

import app.ninjin.springboottemplate.organization.application.port.in.PositionUseCase;
import app.ninjin.springboottemplate.organization.application.port.out.PositionRepository;
import app.ninjin.springboottemplate.organization.domain.Position;
import app.ninjin.springboottemplate.organization.domain.PositionNotFoundException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 役職に関するユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
public class PositionApplicationService implements PositionUseCase {

  private final PositionRepository positionRepository;

  PositionApplicationService(PositionRepository positionRepository) {
    this.positionRepository = positionRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public List<Position> findAll() {
    return positionRepository.findAll();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Position> findById(Long id) {
    return positionRepository.findById(id);
  }

  @Override
  public Position create(String name, int level) {
    Long id = positionRepository.insert(name, level);
    return positionRepository.findById(id).orElseThrow(() -> new PositionNotFoundException(id));
  }

  @Override
  public Position update(Long id, String name, int level) {
    positionRepository.findById(id).orElseThrow(() -> new PositionNotFoundException(id));
    positionRepository.update(id, name, level);
    return positionRepository.findById(id).orElseThrow(() -> new PositionNotFoundException(id));
  }

  @Override
  public void delete(Long id) {
    positionRepository.findById(id).orElseThrow(() -> new PositionNotFoundException(id));
    positionRepository.delete(id);
  }
}
