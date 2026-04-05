package app.ninjin.springboottemplate.user.application;

import app.ninjin.springboottemplate.user.application.port.in.UserUseCase;
import app.ninjin.springboottemplate.user.application.port.in.dto.UserDto;
import app.ninjin.springboottemplate.user.application.port.in.dto.UserListItem;
import app.ninjin.springboottemplate.user.application.port.out.UserRepository;
import app.ninjin.springboottemplate.user.domain.EmailAlreadyExistsException;
import app.ninjin.springboottemplate.user.domain.User;
import app.ninjin.springboottemplate.user.domain.UserNotFoundException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ユーザー管理のビジネスロジックを提供するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class UserApplicationService implements UserUseCase {

  private final UserRepository userRepository;

  @Override
  @Transactional(readOnly = true)
  public List<UserListItem> findAll() {
    return userRepository.findAllWithOrganization();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<UserDto> findById(Long id) {
    return userRepository.findById(id).map(UserApplicationService::toDto);
  }

  /**
   * {@inheritDoc}
   *
   * <p>事前チェックとDB制約の両方でメール重複を防止する。 事前チェック（{@code existsByEmail}）と INSERT の間にレースコンディションが発生する可能性があるため、
   * {@link DuplicateKeyException} もキャッチしてフォールバックとする。
   */
  @Override
  public UserDto create(
      String name,
      String email,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role) {
    if (userRepository.existsByEmail(email)) {
      throw new EmailAlreadyExistsException(email);
    }
    try {
      Long id = userRepository.insert(name, email, departmentId, positionId, role);
      return toDto(requireUser(id));
    } catch (DuplicateKeyException e) {
      throw new EmailAlreadyExistsException(email);
    }
  }

  /**
   * {@inheritDoc}
   *
   * <p>事前チェックとDB制約の両方でメール重複を防止する。 事前チェック（{@code existsByEmailExcludingId}）と UPDATE
   * の間にレースコンディションが発生する可能性があるため、 {@link DuplicateKeyException} もキャッチしてフォールバックとする。
   */
  @Override
  public UserDto update(
      Long id,
      String name,
      String email,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role) {
    requireExistingUser(id);
    if (userRepository.existsByEmailExcludingId(email, id)) {
      throw new EmailAlreadyExistsException(email);
    }
    try {
      userRepository.update(id, name, email, departmentId, positionId, role);
    } catch (DuplicateKeyException e) {
      throw new EmailAlreadyExistsException(email);
    }
    return toDto(requireUser(id));
  }

  @Override
  public void toggleEnabled(Long id) {
    User user = requireExistingUser(id);
    userRepository.updateEnabled(id, !user.enabled());
  }

  private User requireExistingUser(Long id) {
    return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
  }

  private User requireUser(Long id) {
    return userRepository
        .findById(id)
        .orElseThrow(() -> new IllegalStateException("ユーザーの取得に失敗しました: id=" + id));
  }

  private static UserDto toDto(User user) {
    return new UserDto(
        user.id(),
        user.name(),
        user.email(),
        user.departmentId(),
        user.positionId(),
        user.role(),
        user.enabled(),
        user.createdAt(),
        user.updatedAt());
  }
}
