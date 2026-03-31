package app.ninjin.springboottemplate.user.adapter.out.persistence;

import app.ninjin.springboottemplate.user.application.port.in.UserListItem;
import app.ninjin.springboottemplate.user.application.port.out.UserRepository;
import app.ninjin.springboottemplate.user.domain.User;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;

/** {@link UserRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisUserRepository implements UserRepository {

  private final UserMapper mapper;

  @Override
  public List<UserListItem> findAllWithOrganization() {
    return mapper.findAllWithOrganization();
  }

  @Override
  public Optional<User> findById(Long id) {
    return Optional.ofNullable(mapper.findById(id));
  }

  @Override
  public Long insert(
      String name,
      String email,
      String passwordHash,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role) {
    return mapper.insert(name, email, passwordHash, departmentId, positionId, role);
  }

  @Override
  public void update(
      Long id,
      String name,
      String email,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role) {
    mapper.update(id, name, email, departmentId, positionId, role);
  }

  @Override
  public void updatePassword(Long id, String passwordHash) {
    mapper.updatePassword(id, passwordHash);
  }

  @Override
  public void updateEnabled(Long id, boolean enabled) {
    mapper.updateEnabled(id, enabled);
  }

  @Override
  public boolean existsByEmail(String email) {
    return mapper.existsByEmail(email);
  }

  @Override
  public boolean existsByEmailExcludingId(String email, Long id) {
    return mapper.existsByEmailExcludingId(email, id);
  }
}
