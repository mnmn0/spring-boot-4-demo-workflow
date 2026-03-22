package app.ninjin.springboottemplate.master;

import static org.assertj.core.api.Assertions.assertThat;

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class ApplicationTypeRepositoryTest {

  @Autowired ApplicationTypeRepository applicationTypeRepository;

  @Test
  @DisplayName("申請種別を登録して全件取得できること")
  void insert_and_findAll() {
    var id = applicationTypeRepository.insert("休暇申請", "休暇を申請する種別");

    var types = applicationTypeRepository.findAll();

    assertThat(types).anyMatch(t -> t.id().equals(id) && t.name().equals("休暇申請"));
  }

  @Test
  @DisplayName("有効な申請種別のみ取得できること")
  void findAllEnabled_returns_only_enabled() {
    var enabledId = applicationTypeRepository.insert("有効な種別", null);
    var disabledId = applicationTypeRepository.insert("無効な種別", null);
    applicationTypeRepository.updateEnabled(disabledId, false);

    var enabledTypes = applicationTypeRepository.findAllEnabled();

    assertThat(enabledTypes).anyMatch(t -> t.id().equals(enabledId));
    assertThat(enabledTypes).noneMatch(t -> t.id().equals(disabledId));
  }

  @Test
  @DisplayName("IDで申請種別を取得できること")
  void findById_returns_type_when_found() {
    var id = applicationTypeRepository.insert("出張申請", "出張を申請する種別");

    var result = applicationTypeRepository.findById(id);

    assertThat(result).isPresent();
    assertThat(result.get().name()).isEqualTo("出張申請");
    assertThat(result.get().description()).isEqualTo("出張を申請する種別");
  }

  @Test
  @DisplayName("存在しないIDを指定した場合、空のOptionalを返すこと")
  void findById_returns_empty_when_not_found() {
    assertThat(applicationTypeRepository.findById(99999L)).isEmpty();
  }

  @Test
  @DisplayName("申請種別の名前と説明を更新できること")
  void update_changes_name_and_description() {
    var id = applicationTypeRepository.insert("旧名", "旧説明");

    applicationTypeRepository.update(id, "新名", "新説明");

    var updated = applicationTypeRepository.findById(id);
    assertThat(updated).isPresent();
    assertThat(updated.get().name()).isEqualTo("新名");
    assertThat(updated.get().description()).isEqualTo("新説明");
  }

  @Test
  @DisplayName("申請種別の有効フラグを切り替えできること")
  void updateEnabled_toggles_flag() {
    var id = applicationTypeRepository.insert("種別", null);

    applicationTypeRepository.updateEnabled(id, false);

    var disabled = applicationTypeRepository.findById(id);
    assertThat(disabled).isPresent();
    assertThat(disabled.get().enabled()).isFalse();

    applicationTypeRepository.updateEnabled(id, true);

    var enabled = applicationTypeRepository.findById(id);
    assertThat(enabled).isPresent();
    assertThat(enabled.get().enabled()).isTrue();
  }
}
