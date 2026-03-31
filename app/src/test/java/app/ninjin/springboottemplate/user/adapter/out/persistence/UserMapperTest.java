package app.ninjin.springboottemplate.user.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import app.ninjin.springboottemplate.organization.application.port.out.DepartmentRepository;
import app.ninjin.springboottemplate.organization.application.port.out.PositionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class UserMapperTest {

  @Autowired UserMapper userMapper;
  @Autowired DepartmentRepository departmentRepository;
  @Autowired PositionRepository positionRepository;

  @Test
  @DisplayName("組織情報付きでユーザー一覧を取得できること")
  void findAllWithOrganization_returns_users_with_department_and_position_names() {
    var deptId = departmentRepository.insert("営業部", null, "/");
    var posId = positionRepository.insert("部長", 2);
    var userId = userMapper.insert("Alice", "alice@example.com", "hash1", deptId, posId, "USER");

    var items = userMapper.findAllWithOrganization();

    assertThat(items).isNotEmpty();
    var item = items.stream().filter(i -> i.id().equals(userId)).findFirst().orElseThrow();
    assertThat(item.name()).isEqualTo("Alice");
    assertThat(item.email()).isEqualTo("alice@example.com");
    assertThat(item.departmentName()).isEqualTo("営業部");
    assertThat(item.positionName()).isEqualTo("部長");
    assertThat(item.role()).isEqualTo("USER");
    assertThat(item.enabled()).isTrue();
    assertThat(item.createdAt()).isNotNull();
  }

  @Test
  @DisplayName("部署・役職なしのユーザーでも一覧取得できること")
  void findAllWithOrganization_returns_users_without_organization() {
    var userId = userMapper.insert("Bob", "bob@example.com", "hash2", null, null, "ADMIN");

    var items = userMapper.findAllWithOrganization();

    var item = items.stream().filter(i -> i.id().equals(userId)).findFirst().orElseThrow();
    assertThat(item.departmentName()).isNull();
    assertThat(item.positionName()).isNull();
    assertThat(item.role()).isEqualTo("ADMIN");
  }

  @Test
  @DisplayName("IDで全フィールドを含むユーザーを取得できること")
  void findById_returns_full_user_record() {
    var deptId = departmentRepository.insert("開発部", null, "/");
    var posId = positionRepository.insert("課長", 3);
    var userId =
        userMapper.insert("Charlie", "charlie@example.com", "hash3", deptId, posId, "USER");

    var user = userMapper.findById(userId);

    assertThat(user).isNotNull();
    assertThat(user.id()).isEqualTo(userId);
    assertThat(user.name()).isEqualTo("Charlie");
    assertThat(user.email()).isEqualTo("charlie@example.com");
    assertThat(user.passwordHash()).isEqualTo("hash3");
    assertThat(user.departmentId()).isEqualTo(deptId);
    assertThat(user.positionId()).isEqualTo(posId);
    assertThat(user.role()).isEqualTo("USER");
    assertThat(user.enabled()).isTrue();
    assertThat(user.createdAt()).isNotNull();
    assertThat(user.updatedAt()).isNotNull();
  }

  @Test
  @DisplayName("存在しないIDを指定した場合、nullを返すこと")
  void findById_returns_null_when_not_found() {
    assertThat(userMapper.findById(99999L)).isNull();
  }

  @Test
  @DisplayName("ユーザーを挿入して生成されたIDを返すこと")
  void insert_returns_generated_id() {
    var id = userMapper.insert("Dave", "dave@example.com", "hash4", null, null, "USER");

    assertThat(id).isNotNull();
    assertThat(id).isPositive();

    var user = userMapper.findById(id);
    assertThat(user).isNotNull();
    assertThat(user.name()).isEqualTo("Dave");
  }

  @Test
  @DisplayName("ユーザー情報を更新できること")
  void update_changes_user_fields() {
    var deptId1 = departmentRepository.insert("旧部署", null, "/");
    var deptId2 = departmentRepository.insert("新部署", null, "/");
    var posId1 = positionRepository.insert("旧役職", 1);
    var posId2 = positionRepository.insert("新役職", 2);
    var userId =
        userMapper.insert("Before", "before@example.com", "hash5", deptId1, posId1, "USER");

    userMapper.update(userId, "After", "after@example.com", deptId2, posId2, "ADMIN");

    var updated = userMapper.findById(userId);
    assertThat(updated).isNotNull();
    assertThat(updated.name()).isEqualTo("After");
    assertThat(updated.email()).isEqualTo("after@example.com");
    assertThat(updated.departmentId()).isEqualTo(deptId2);
    assertThat(updated.positionId()).isEqualTo(posId2);
    assertThat(updated.role()).isEqualTo("ADMIN");
  }

  @Test
  @DisplayName("パスワードハッシュを更新できること")
  void updatePassword_changes_password_hash() {
    var userId = userMapper.insert("Eve", "eve@example.com", "old_hash", null, null, "USER");

    userMapper.updatePassword(userId, "new_hash");

    var updated = userMapper.findById(userId);
    assertThat(updated).isNotNull();
    assertThat(updated.passwordHash()).isEqualTo("new_hash");
  }

  @Test
  @DisplayName("有効フラグを切り替えできること")
  void updateEnabled_toggles_enabled_flag() {
    var userId = userMapper.insert("Frank", "frank@example.com", "hash6", null, null, "USER");

    userMapper.updateEnabled(userId, false);

    var disabled = userMapper.findById(userId);
    assertThat(disabled).isNotNull();
    assertThat(disabled.enabled()).isFalse();

    userMapper.updateEnabled(userId, true);

    var enabled = userMapper.findById(userId);
    assertThat(enabled).isNotNull();
    assertThat(enabled.enabled()).isTrue();
  }

  @Test
  @DisplayName("メールアドレスが存在する場合、trueを返すこと")
  void existsByEmail_returns_true_when_email_exists() {
    userMapper.insert("Grace", "grace@example.com", "hash7", null, null, "USER");

    assertThat(userMapper.existsByEmail("grace@example.com")).isTrue();
  }

  @Test
  @DisplayName("メールアドレスが存在しない場合、falseを返すこと")
  void existsByEmail_returns_false_when_email_not_exists() {
    assertThat(userMapper.existsByEmail("nonexistent@example.com")).isFalse();
  }

  @Test
  @DisplayName("他ユーザーが同じメールアドレスを持つ場合、trueを返すこと")
  void existsByEmailExcludingId_returns_true_when_other_user_has_email() {
    userMapper.insert("Hank", "hank@example.com", "hash8", null, null, "USER");
    var otherId = userMapper.insert("Ivan", "ivan@example.com", "hash9", null, null, "USER");

    assertThat(userMapper.existsByEmailExcludingId("hank@example.com", otherId)).isTrue();
  }

  @Test
  @DisplayName("自分自身のメールアドレスの場合、falseを返すこと")
  void existsByEmailExcludingId_returns_false_when_own_email() {
    var userId = userMapper.insert("Jack", "jack@example.com", "hash10", null, null, "USER");

    assertThat(userMapper.existsByEmailExcludingId("jack@example.com", userId)).isFalse();
  }
}
