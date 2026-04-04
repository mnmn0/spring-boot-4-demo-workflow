package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** {@link ApplicantReferenceRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisApplicantReferenceRepository implements ApplicantReferenceRepository {

  private final ApplicantRefMapper mapper;

  @Override
  public Optional<Long> findUserIdByEmail(String email) {
    return Optional.ofNullable(mapper.findUserIdByEmail(email));
  }

  @Override
  public Optional<UserReference> findUserById(Long userId) {
    return Optional.ofNullable(mapper.findUserById(userId));
  }

  @Override
  public Optional<String> findUserNameById(Long userId) {
    return Optional.ofNullable(mapper.findUserNameById(userId));
  }

  @Override
  public List<UserReference> findUsersByDepartmentId(Long departmentId) {
    return mapper.findUsersByDepartmentId(departmentId);
  }

  @Override
  public Optional<DepartmentReference> findDepartmentById(Long departmentId) {
    return Optional.ofNullable(mapper.findDepartmentById(departmentId));
  }

  @Override
  public Optional<PositionReference> findPositionById(Long positionId) {
    return Optional.ofNullable(mapper.findPositionById(positionId));
  }

  @Override
  public List<UserReference> findAllEnabledUsers() {
    return mapper.findAllEnabledUsers();
  }
}
