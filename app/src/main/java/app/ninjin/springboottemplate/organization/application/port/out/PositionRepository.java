package app.ninjin.springboottemplate.organization.application.port.out;

import app.ninjin.springboottemplate.organization.domain.Position;
import java.util.List;
import java.util.Optional;

public interface PositionRepository {

  List<Position> findAll();

  Optional<Position> findById(Long id);

  Long insert(String name, int level);

  void update(Long id, String name, int level);

  void delete(Long id);
}
