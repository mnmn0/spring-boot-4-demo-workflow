package app.ninjin.springboottemplate.master;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import app.ninjin.springboottemplate.master.application.ApplicationTypeApplicationService;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNameAlreadyExistsException;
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

    var result = applicationTypeService.findAll();

    assertThat(result).hasSize(2);
    assertThat(result.get(0).name()).isEqualTo("休暇申請");
    assertThat(result.get(1).name()).isEqualTo("経費申請");
  }

  @Test
  @DisplayName("有効な申請種別のみを返すこと")
  void findAllEnabled_returns_enabled_only() {
    var types = List.of(type(1L, "休暇申請", true));
    given(applicationTypeRepository.findAllEnabled()).willReturn(types);

    var result = applicationTypeService.findAllEnabled();

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().name()).isEqualTo("休暇申請");
    assertThat(result.getFirst().enabled()).isTrue();
  }

  @Test
  @DisplayName("IDで申請種別を取得できること")
  void findById_returns_application_type() {
    var applicationType = type(1L, "休暇申請", true);
    given(applicationTypeRepository.findById(1L)).willReturn(Optional.of(applicationType));

    var result = applicationTypeService.findById(1L);

    assertThat(result).isPresent();
    assertThat(result.get().name()).isEqualTo("休暇申請");
  }

  @Test
  @DisplayName("申請種別を作成できること")
  void create_inserts_and_returns() {
    given(applicationTypeRepository.existsByName("休暇申請")).willReturn(false);
    given(applicationTypeRepository.insert("休暇申請", "休暇の申請")).willReturn(1L);
    given(applicationTypeRepository.findById(1L))
        .willReturn(Optional.of(new ApplicationType(1L, "休暇申請", "休暇の申請", true, NOW, NOW)));

    var result = applicationTypeService.create("休暇申請", "休暇の申請");

    assertThat(result.name()).isEqualTo("休暇申請");
    assertThat(result.description()).isEqualTo("休暇の申請");
  }

  @Test
  @DisplayName("同名の申請種別が存在する場合、作成時に例外が発生すること")
  void create_throws_when_name_exists() {
    given(applicationTypeRepository.existsByName("休暇申請")).willReturn(true);

    assertThatThrownBy(() -> applicationTypeService.create("休暇申請", null))
        .isInstanceOf(ApplicationTypeNameAlreadyExistsException.class);
  }

  @Test
  @DisplayName("更新件数が0の場合、更新時に例外が発生すること")
  void update_throws_when_not_found() {
    given(applicationTypeRepository.existsByNameExcludingId("名前", 99L)).willReturn(false);
    given(applicationTypeRepository.update(99L, "名前", null)).willReturn(0);

    assertThatThrownBy(() -> applicationTypeService.update(99L, "名前", null))
        .isInstanceOf(ApplicationTypeNotFoundException.class);
  }

  @Test
  @DisplayName("申請種別の名前と説明を更新できること")
  void update_changes_name_and_description() {
    given(applicationTypeRepository.existsByNameExcludingId("新名", 1L)).willReturn(false);
    given(applicationTypeRepository.update(1L, "新名", "新しい説明")).willReturn(1);
    given(applicationTypeRepository.findById(1L))
        .willReturn(Optional.of(new ApplicationType(1L, "新名", "新しい説明", true, NOW, NOW)));

    var result = applicationTypeService.update(1L, "新名", "新しい説明");

    assertThat(result.name()).isEqualTo("新名");
    assertThat(result.description()).isEqualTo("新しい説明");
    then(applicationTypeRepository).should().update(1L, "新名", "新しい説明");
  }

  @Test
  @DisplayName("更新時に同名の別の申請種別が存在する場合、例外が発生すること")
  void update_throws_when_name_exists() {
    given(applicationTypeRepository.existsByNameExcludingId("既存名", 1L)).willReturn(true);

    assertThatThrownBy(() -> applicationTypeService.update(1L, "既存名", null))
        .isInstanceOf(ApplicationTypeNameAlreadyExistsException.class);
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
    given(applicationTypeRepository.updateEnabled(1L, false)).willReturn(1);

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
    given(applicationTypeRepository.updateEnabled(1L, true)).willReturn(1);

    var result = applicationTypeService.toggleEnabled(1L);

    assertThat(result.enabled()).isTrue();
    then(applicationTypeRepository).should().updateEnabled(1L, true);
  }
}
