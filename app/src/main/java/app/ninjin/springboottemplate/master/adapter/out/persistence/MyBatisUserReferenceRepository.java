package app.ninjin.springboottemplate.master.adapter.out.persistence;

import app.ninjin.springboottemplate.master.application.port.out.UserReferenceRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** {@link UserReferenceRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisUserReferenceRepository implements UserReferenceRepository {

  private final UserReferenceMapper mapper;

  @Override
  public boolean existsById(Long userId) {
    return mapper.existsById(userId);
  }

  @Override
  public Optional<String> findNameById(Long userId) {
    return Optional.ofNullable(mapper.findNameById(userId));
  }

  @Override
  public List<UserReference> findAllEnabled() {
    return mapper.findAllEnabled();
  }
}
