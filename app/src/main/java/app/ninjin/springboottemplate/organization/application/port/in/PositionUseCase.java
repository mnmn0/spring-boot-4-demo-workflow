package app.ninjin.springboottemplate.organization.application.port.in;

import app.ninjin.springboottemplate.organization.domain.Position;
import java.util.List;
import java.util.Optional;

public interface PositionUseCase {

  List<Position> findAll();

  Optional<Position> findById(Long id);

  Position create(String name, int level);

  Position update(Long id, String name, int level);

  void delete(Long id);
}
