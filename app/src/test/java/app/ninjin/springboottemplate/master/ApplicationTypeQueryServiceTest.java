package app.ninjin.springboottemplate.master;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.master.application.ApplicationTypeQueryService;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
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
class ApplicationTypeQueryServiceTest {

  @Mock ApplicationTypeRepository applicationTypeRepository;

  @InjectMocks ApplicationTypeQueryService applicationTypeService;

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
}
