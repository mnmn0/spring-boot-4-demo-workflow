package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** {@link ApplicationTypeReferenceRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisApplicationTypeReferenceRepository implements ApplicationTypeReferenceRepository {

  private final ApplicationTypeRefMapper mapper;

  @Override
  public Optional<ApplicationTypeReference> findById(Long id) {
    return Optional.ofNullable(mapper.findById(id));
  }

  @Override
  public List<ApplicationTypeReference> findAllEnabled() {
    return mapper.findAllEnabled();
  }
}
