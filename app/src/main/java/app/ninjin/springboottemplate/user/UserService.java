package app.ninjin.springboottemplate.user;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ユーザー管理のビジネスロジックを提供するサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;

  /**
   * 全ユーザーを組織情報付きで取得する。
   *
   * @return ユーザー一覧（部署名・役職名を含む）
   */
  @Transactional(readOnly = true)
  public List<UserListItem> findAll() {
    return userMapper.findAllWithOrganization();
  }

  /**
   * IDでユーザーを取得する。
   *
   * @param id ユーザーID
   * @return 該当ユーザー（存在しない場合は空）
   */
  @Transactional(readOnly = true)
  public Optional<User> findById(Long id) {
    return Optional.ofNullable(userMapper.findById(id));
  }

  /**
   * 新規ユーザーを作成する。
   *
   * <p>事前チェックとDB制約の両方でメール重複を防止する。 事前チェック（{@code existsByEmail}）と INSERT の間にレースコンディションが発生する可能性があるため、
   * {@link DuplicateKeyException} もキャッチしてフォールバックとする。
   *
   * @param name ユーザー名
   * @param email メールアドレス
   * @param rawPassword 平文パスワード（ハッシュ化して保存される）
   * @param departmentId 所属部署ID
   * @param positionId 役職ID
   * @param role ロール
   * @return 作成されたユーザー
   * @throws EmailAlreadyExistsException メールアドレスが既に使用されている場合
   */
  public User create(
      String name,
      String email,
      String rawPassword,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role) {
    if (userMapper.existsByEmail(email)) {
      throw new EmailAlreadyExistsException(email);
    }
    String hash = Objects.requireNonNull(passwordEncoder.encode(rawPassword));
    try {
      Long id = userMapper.insert(name, email, hash, departmentId, positionId, role);
      return requireUser(id);
    } catch (DuplicateKeyException e) {
      throw new EmailAlreadyExistsException(email);
    }
  }

  /**
   * ユーザー情報を更新する。
   *
   * <p>事前チェックとDB制約の両方でメール重複を防止する。 事前チェック（{@code existsByEmailExcludingId}）と UPDATE
   * の間にレースコンディションが発生する可能性があるため、 {@link DuplicateKeyException} もキャッチしてフォールバックとする。
   *
   * @param id ユーザーID
   * @param name ユーザー名
   * @param email メールアドレス
   * @param departmentId 所属部署ID
   * @param positionId 役職ID
   * @param role ロール
   * @return 更新後のユーザー
   * @throws UserNotFoundException ユーザーが存在しない場合
   * @throws EmailAlreadyExistsException メールアドレスが他のユーザーに使用されている場合
   */
  public User update(
      Long id,
      String name,
      String email,
      @Nullable Long departmentId,
      @Nullable Long positionId,
      String role) {
    requireExistingUser(id);
    if (userMapper.existsByEmailExcludingId(email, id)) {
      throw new EmailAlreadyExistsException(email);
    }
    try {
      userMapper.update(id, name, email, departmentId, positionId, role);
    } catch (DuplicateKeyException e) {
      throw new EmailAlreadyExistsException(email);
    }
    return requireUser(id);
  }

  /**
   * パスワードをリセットする。
   *
   * @param id ユーザーID
   * @param rawPassword 新しい平文パスワード
   * @throws UserNotFoundException ユーザーが存在しない場合
   */
  public void resetPassword(Long id, String rawPassword) {
    requireExistingUser(id);
    String hash = Objects.requireNonNull(passwordEncoder.encode(rawPassword));
    userMapper.updatePassword(id, hash);
  }

  /**
   * ユーザーの有効/無効を切り替える。
   *
   * @param id ユーザーID
   * @throws UserNotFoundException ユーザーが存在しない場合
   */
  public void toggleEnabled(Long id) {
    User user = requireExistingUser(id);
    userMapper.updateEnabled(id, !user.enabled());
  }

  private User requireExistingUser(Long id) {
    @Nullable User user = userMapper.findById(id);
    if (user == null) {
      throw new UserNotFoundException(id);
    }
    return user;
  }

  private User requireUser(Long id) {
    @Nullable User user = userMapper.findById(id);
    if (user == null) {
      throw new IllegalStateException("ユーザーの取得に失敗しました: id=" + id);
    }
    return user;
  }
}
