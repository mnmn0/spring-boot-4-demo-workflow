package app.ninjin.springboottemplate.master;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.master.application.RouteTemplateQueryService;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.application.port.out.FormFieldDefinitionRepository;
import app.ninjin.springboottemplate.master.application.port.out.PositionReferenceRepository;
import app.ninjin.springboottemplate.master.application.port.out.RouteTemplateRepository;
import app.ninjin.springboottemplate.master.application.port.out.UserReferenceRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import app.ninjin.springboottemplate.master.domain.ApprovalType;
import app.ninjin.springboottemplate.master.domain.FieldType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.RouteTemplate;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStep;
import app.ninjin.springboottemplate.master.domain.StepCondition;
import app.ninjin.springboottemplate.master.domain.StepType;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
@DisplayName("ルートテンプレートクエリサービス")
class RouteTemplateQueryServiceTest {

  @Mock RouteTemplateRepository routeTemplateRepository;
  @Mock ApplicationTypeRepository applicationTypeRepository;
  @Mock FormFieldDefinitionRepository formFieldDefinitionRepository;
  @Mock UserReferenceRepository userReferenceRepository;
  @Mock PositionReferenceRepository positionReferenceRepository;
  @Spy JsonMapper jsonMapper = JsonMapper.builder().build();

  @InjectMocks RouteTemplateQueryService service;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private RouteTemplate template(Long appTypeId) {
    return new RouteTemplate(1L, appTypeId, NOW, NOW);
  }

  @Test
  @DisplayName("テンプレートが存在する場合、ステップ・ユーザー名・役職名・条件JSONを含むデータを返すこと")
  void returns_data_when_template_exists() {
    var appType = new ApplicationType(5L, "経費精算", null, true, NOW, NOW);
    given(applicationTypeRepository.findById(5L)).willReturn(Optional.of(appType));
    given(routeTemplateRepository.findByApplicationTypeId(5L))
        .willReturn(Optional.of(template(5L)));

    var condition = new StepCondition("amount", ">=", "100000");
    var step1 =
        new RouteTemplateStep(
            10L, 1L, 0, StepType.SPECIFIC_USER, ApprovalType.APPROVE, 100L, null, null, NOW, NOW);
    var step2 =
        new RouteTemplateStep(
            11L,
            1L,
            1,
            StepType.SPECIFIC_ROLE,
            ApprovalType.APPROVE,
            null,
            200L,
            condition,
            NOW,
            NOW);
    given(routeTemplateRepository.findStepsByRouteTemplateId(1L)).willReturn(List.of(step1, step2));

    var condField =
        new FormFieldDefinition(
            1L, 5L, 0, "amount", "金額", FieldType.NUMBER, true, List.of(), true, false, NOW, NOW);
    var nonCondField =
        new FormFieldDefinition(
            2L, 5L, 1, "note", "備考", FieldType.TEXT, false, List.of(), false, false, NOW, NOW);
    given(formFieldDefinitionRepository.findByApplicationTypeId(5L))
        .willReturn(List.of(condField, nonCondField));

    given(userReferenceRepository.findNameById(100L)).willReturn(Optional.of("田中太郎"));
    given(positionReferenceRepository.findNameById(200L)).willReturn(Optional.of("部長"));
    given(userReferenceRepository.findAllEnabled())
        .willReturn(List.of(new UserReferenceRepository.UserReference(100L, "田中太郎")));
    given(positionReferenceRepository.findAll())
        .willReturn(List.of(new PositionReferenceRepository.PositionReference(200L, "部長")));

    var result = service.loadIndexData(5L);

    assertThat(result.applicationType()).isEqualTo(appType);
    assertThat(result.routeTemplate()).isNotNull();
    assertThat(result.steps()).hasSize(2);
    assertThat(result.conditionFields()).hasSize(1);
    assertThat(result.conditionFields().getFirst().fieldName()).isEqualTo("amount");
    assertThat(result.userNameMap()).containsEntry(100L, "田中太郎");
    assertThat(result.positionNameMap()).containsEntry(200L, "部長");
    assertThat(result.conditionJsonMap()).containsKey(11L);
    assertThat(result.users()).hasSize(1);
    assertThat(result.positions()).hasSize(1);
  }

  @Test
  @DisplayName("テンプレートが存在しない場合、空のステップリストを返すこと")
  void returns_empty_steps_when_no_template() {
    var appType = new ApplicationType(5L, "経費精算", null, true, NOW, NOW);
    given(applicationTypeRepository.findById(5L)).willReturn(Optional.of(appType));
    given(routeTemplateRepository.findByApplicationTypeId(5L)).willReturn(Optional.empty());
    given(formFieldDefinitionRepository.findByApplicationTypeId(5L)).willReturn(List.of());
    given(userReferenceRepository.findAllEnabled()).willReturn(List.of());
    given(positionReferenceRepository.findAll()).willReturn(List.of());

    var result = service.loadIndexData(5L);

    assertThat(result.applicationType()).isEqualTo(appType);
    assertThat(result.routeTemplate()).isNull();
    assertThat(result.steps()).isEmpty();
    assertThat(result.conditionFields()).isEmpty();
    assertThat(result.conditionJsonMap()).isEmpty();
    assertThat(result.userNameMap()).isEmpty();
    assertThat(result.positionNameMap()).isEmpty();
  }

  @Test
  @DisplayName("存在しない申請種別IDの場合、例外が発生すること")
  void throws_when_application_type_not_found() {
    given(applicationTypeRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> service.loadIndexData(99L))
        .isInstanceOf(ApplicationTypeNotFoundException.class);
  }
}
