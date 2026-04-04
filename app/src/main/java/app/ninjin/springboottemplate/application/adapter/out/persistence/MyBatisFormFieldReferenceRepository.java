package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** {@link FormFieldReferenceRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisFormFieldReferenceRepository implements FormFieldReferenceRepository {

  private final FormFieldRefMapper mapper;

  @Override
  public List<FormFieldReference> findByApplicationTypeId(Long applicationTypeId) {
    return mapper.findByApplicationTypeId(applicationTypeId);
  }
}
