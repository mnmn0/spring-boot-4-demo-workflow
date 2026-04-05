package app.ninjin.springboottemplate.organization.application;

import app.ninjin.springboottemplate.organization.application.port.in.PositionUseCase;
import app.ninjin.springboottemplate.organization.application.port.in.dto.PositionDto;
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
  public List<PositionDto> findAll() {
    return positionRepository.findAll().stream().map(PositionApplicationService::toDto).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<PositionDto> findById(Long id) {
    return positionRepository.findById(id).map(PositionApplicationService::toDto);
  }

  @Override
  public PositionDto create(String name, int level) {
    Long id = positionRepository.insert(name, level);
    return toDto(
        positionRepository.findById(id).orElseThrow(() -> new PositionNotFoundException(id)));
  }

  @Override
  public PositionDto update(Long id, String name, int level) {
    Position existing =
        positionRepository.findById(id).orElseThrow(() -> new PositionNotFoundException(id));
    positionRepository.update(existing.id(), name, level);
    return toDto(
        positionRepository.findById(id).orElseThrow(() -> new PositionNotFoundException(id)));
  }

  @Override
  public void delete(Long id) {
    Position existing =
        positionRepository.findById(id).orElseThrow(() -> new PositionNotFoundException(id));
    positionRepository.delete(existing.id());
  }

  private static PositionDto toDto(Position pos) {
    return new PositionDto(pos.id(), pos.name(), pos.level(), pos.createdAt());
  }
}
