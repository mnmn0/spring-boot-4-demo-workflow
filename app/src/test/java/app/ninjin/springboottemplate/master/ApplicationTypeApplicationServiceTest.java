package app.ninjin.springboottemplate.master;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import app.ninjin.springboottemplate.master.application.ApplicationTypeApplicationService;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApplicationTypeApplicationServiceTest {

  @Mock ApplicationTypeRepository applicationTypeRepository;

  @InjectMocks ApplicationTypeApplicationService applicationTypeService;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private ApplicationType type(Long id, String name, boolean enabled) {
    return new ApplicationType(id, name, null, enabled, NOW, NOW);
  }

  @Test
  @DisplayName("全件取得でリポジトリの結果を返すこと")
  void findAll_returns_all() {
    var types = List.of(type(1L, "休暇申請", true), type(2L, "経費申請", true));
    given(applicationTypeRepository.findAll()).willReturn(types);

    assertThat(applicationTypeService.findAll()).isEqualTo(types);
  }

  @Test
  @DisplayName("有効な申請種別のみを返すこと")
  void findAllEnabled_returns_enabled_only() {
    var types = List.of(type(1L, "休暇申請", true));
    given(applicationTypeRepository.findAllEnabled()).willReturn(types);

    assertThat(applicationTypeService.findAllEnabled()).isEqualTo(types);
  }

  @Test
  @DisplayName("IDで申請種別を取得できること")
  void findById_returns_application_type() {
    var applicationType = type(1L, "休暇申請", true);
    given(applicationTypeRepository.findById(1L)).willReturn(Optional.of(applicationType));

    assertThat(applicationTypeService.findById(1L)).hasValue(applicationType);
  }

  @Test
  @DisplayName("申請種別を作成できること")
  void create_inserts_and_returns() {
    given(applicationTypeRepository.insert("休暇申請", "休暇の申請")).willReturn(1L);
    given(applicationTypeRepository.findById(1L))
        .willReturn(Optional.of(new ApplicationType(1L, "休暇申請", "休暇の申請", true, NOW, NOW)));

    var result = applicationTypeService.create("休暇申請", "休暇の申請");

    assertThat(result.name()).isEqualTo("休暇申請");
    assertThat(result.description()).isEqualTo("休暇の申請");
  }

  @Test
  @DisplayName("存在しない申請種別を更新しようとすると例外が発生すること")
  void update_throws_when_not_found() {
    given(applicationTypeRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> applicationTypeService.update(99L, "名前", null))
        .isInstanceOf(ApplicationTypeNotFoundException.class);
  }

  @Test
  @DisplayName("申請種別の名前と説明を更新できること")
  void update_changes_name_and_description() {
    given(applicationTypeRepository.findById(1L))
        .willReturn(Optional.of(type(1L, "旧名", true)))
        .willReturn(Optional.of(new ApplicationType(1L, "新名", "新しい説明", true, NOW, NOW)));

    var result = applicationTypeService.update(1L, "新名", "新しい説明");

    assertThat(result.name()).isEqualTo("新名");
    assertThat(result.description()).isEqualTo("新しい説明");
    then(applicationTypeRepository).should().update(1L, "新名", "新しい説明");
  }

  @Test
  @DisplayName("存在しない申請種別の有効・無効を切り替えようとすると例外が発生すること")
  void toggleEnabled_throws_when_not_found() {
    given(applicationTypeRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> applicationTypeService.toggleEnabled(99L))
        .isInstanceOf(ApplicationTypeNotFoundException.class);
  }

  @Test
  @DisplayName("有効な申請種別を無効に切り替えられること")
  void toggleEnabled_disables_when_enabled() {
    given(applicationTypeRepository.findById(1L))
        .willReturn(Optional.of(type(1L, "休暇申請", true)))
        .willReturn(Optional.of(type(1L, "休暇申請", false)));

    var result = applicationTypeService.toggleEnabled(1L);

    assertThat(result.enabled()).isFalse();
    then(applicationTypeRepository).should().updateEnabled(1L, false);
  }

  @Test
  @DisplayName("無効な申請種別を有効に切り替えられること")
  void toggleEnabled_enables_when_disabled() {
    given(applicationTypeRepository.findById(1L))
        .willReturn(Optional.of(type(1L, "休暇申請", false)))
        .willReturn(Optional.of(type(1L, "休暇申請", true)));

    var result = applicationTypeService.toggleEnabled(1L);

    assertThat(result.enabled()).isTrue();
    then(applicationTypeRepository).should().updateEnabled(1L, true);
  }
}
