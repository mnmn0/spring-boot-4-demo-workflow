package app.ninjin.springboottemplate.master;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import app.ninjin.springboottemplate.master.application.RouteTemplateApplicationService;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.ApprovalTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.StepTypeDto;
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
import app.ninjin.springboottemplate.master.domain.InvalidConditionFieldException;
import app.ninjin.springboottemplate.master.domain.RouteTemplate;
import app.ninjin.springboottemplate.master.domain.RouteTemplateAlreadyExistsException;
import app.ninjin.springboottemplate.master.domain.RouteTemplateNotFoundException;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStep;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStepLimitExceededException;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStepNotFoundException;
import app.ninjin.springboottemplate.master.domain.StepCondition;
import app.ninjin.springboottemplate.master.domain.StepType;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class RouteTemplateApplicationServiceTest {

  @Mock RouteTemplateRepository routeTemplateRepository;
  @Mock ApplicationTypeRepository applicationTypeRepository;
  @Mock FormFieldDefinitionRepository formFieldDefinitionRepository;
  @Mock UserReferenceRepository userReferenceRepository;
  @Mock PositionReferenceRepository positionReferenceRepository;
  @Spy JsonMapper jsonMapper = JsonMapper.builder().build();

  @InjectMocks RouteTemplateApplicationService service;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private RouteTemplate template(Long appTypeId) {
    return new RouteTemplate(1L, appTypeId, NOW, NOW);
  }

  private RouteTemplateStep step(Long id, Long templateId, StepType type) {
    return new RouteTemplateStep(
        id, templateId, 0, type, ApprovalType.APPROVE, null, null, null, NOW, NOW);
  }

  @Test
  @DisplayName("ルートテンプレートを作成できること")
  void create_inserts_and_returns() {
    given(applicationTypeRepository.findById(5L))
        .willReturn(Optional.of(new ApplicationType(5L, "経費精算", null, true, NOW, NOW)));
    given(routeTemplateRepository.existsByApplicationTypeId(5L)).willReturn(false);
    given(routeTemplateRepository.insert(5L)).willReturn(1L);
    given(routeTemplateRepository.findByApplicationTypeId(5L))
        .willReturn(Optional.of(template(5L)));

    var result = service.create(5L);

    assertThat(result.applicationTypeId()).isEqualTo(5L);
  }

  @Test
  @DisplayName("存在しない申請種別にテンプレートを作成しようとすると例外が発生すること")
  void create_throws_when_application_type_not_found() {
    given(applicationTypeRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> service.create(99L))
        .isInstanceOf(ApplicationTypeNotFoundException.class);
  }

  @Test
  @DisplayName("既にテンプレートが存在する場合、作成時に例外が発生すること")
  void create_throws_when_already_exists() {
    given(applicationTypeRepository.findById(5L))
        .willReturn(Optional.of(new ApplicationType(5L, "経費精算", null, true, NOW, NOW)));
    given(routeTemplateRepository.existsByApplicationTypeId(5L)).willReturn(true);

    assertThatThrownBy(() -> service.create(5L))
        .isInstanceOf(RouteTemplateAlreadyExistsException.class);
  }

  @Test
  @DisplayName("ステップを追加できること")
  void addStep_inserts_and_returns() {
    given(routeTemplateRepository.findByApplicationTypeId(5L))
        .willReturn(Optional.of(template(5L)));
    given(routeTemplateRepository.countStepsByRouteTemplateId(1L)).willReturn(0);
    given(
            routeTemplateRepository.insertStep(
                eq(1L),
                eq(StepType.APPLICANT_MANAGER),
                eq(ApprovalType.APPROVE),
                any(),
                any(),
                any()))
        .willReturn(10L);
    var expected = step(10L, 1L, StepType.APPLICANT_MANAGER);
    given(routeTemplateRepository.findStepById(10L)).willReturn(Optional.of(expected));

    var result =
        service.addStep(
            5L, StepTypeDto.APPLICANT_MANAGER, ApprovalTypeDto.APPROVE, null, null, null);

    assertThat(result.stepType()).isEqualTo(StepTypeDto.APPLICANT_MANAGER);
  }

  @Test
  @DisplayName("テンプレートが存在しない場合、ステップ追加で例外が発生すること")
  void addStep_throws_when_template_not_found() {
    given(routeTemplateRepository.findByApplicationTypeId(99L)).willReturn(Optional.empty());

    assertThatThrownBy(
            () ->
                service.addStep(
                    99L, StepTypeDto.APPLICANT_MANAGER, ApprovalTypeDto.APPROVE, null, null, null))
        .isInstanceOf(RouteTemplateNotFoundException.class);
  }

  @Test
  @DisplayName("ステップ数が20に達している場合、追加で例外が発生すること")
  void addStep_throws_when_limit_exceeded() {
    given(routeTemplateRepository.findByApplicationTypeId(5L))
        .willReturn(Optional.of(template(5L)));
    given(routeTemplateRepository.countStepsByRouteTemplateId(1L)).willReturn(20);

    assertThatThrownBy(
            () ->
                service.addStep(
                    5L, StepTypeDto.APPLICANT_MANAGER, ApprovalTypeDto.APPROVE, null, null, null))
        .isInstanceOf(RouteTemplateStepLimitExceededException.class);
  }

  @Test
  @DisplayName("SPECIFIC_USERでユーザーIDがnullの場合、例外が発生すること")
  void addStep_throws_when_specific_user_without_user_id() {
    given(routeTemplateRepository.findByApplicationTypeId(5L))
        .willReturn(Optional.of(template(5L)));
    given(routeTemplateRepository.countStepsByRouteTemplateId(1L)).willReturn(0);

    assertThatThrownBy(
            () ->
                service.addStep(
                    5L, StepTypeDto.SPECIFIC_USER, ApprovalTypeDto.APPROVE, null, null, null))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("SPECIFIC_USERで存在しないユーザーIDの場合、例外が発生すること")
  void addStep_throws_when_user_not_found() {
    given(routeTemplateRepository.findByApplicationTypeId(5L))
        .willReturn(Optional.of(template(5L)));
    given(routeTemplateRepository.countStepsByRouteTemplateId(1L)).willReturn(0);
    given(userReferenceRepository.existsById(999L)).willReturn(false);

    assertThatThrownBy(
            () ->
                service.addStep(
                    5L, StepTypeDto.SPECIFIC_USER, ApprovalTypeDto.APPROVE, 999L, null, null))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("条件分岐でusedForCondition=falseのフィールドを指定すると例外が発生すること")
  void addStep_throws_when_condition_field_not_enabled() {
    given(routeTemplateRepository.findByApplicationTypeId(5L))
        .willReturn(Optional.of(template(5L)));
    given(routeTemplateRepository.countStepsByRouteTemplateId(1L)).willReturn(0);

    var field =
        new FormFieldDefinition(
            1L, 5L, 0, "amount", "金額", FieldType.NUMBER, true, List.of(), false, false, NOW, NOW);
    given(formFieldDefinitionRepository.findByApplicationTypeId(5L)).willReturn(List.of(field));

    var conditionJson = "{\"fieldName\":\"amount\",\"operator\":\">=\",\"value\":\"100000\"}";

    assertThatThrownBy(
            () ->
                service.addStep(
                    5L,
                    StepTypeDto.DEPARTMENT_MANAGER,
                    ApprovalTypeDto.APPROVE,
                    null,
                    null,
                    conditionJson))
        .isInstanceOf(InvalidConditionFieldException.class);
  }

  @Test
  @DisplayName("条件分岐でusedForCondition=trueのフィールドを指定すると正常に追加できること")
  void addStep_succeeds_with_valid_condition() {
    given(routeTemplateRepository.findByApplicationTypeId(5L))
        .willReturn(Optional.of(template(5L)));
    given(routeTemplateRepository.countStepsByRouteTemplateId(1L)).willReturn(0);

    var field =
        new FormFieldDefinition(
            1L, 5L, 0, "amount", "金額", FieldType.NUMBER, true, List.of(), true, false, NOW, NOW);
    given(formFieldDefinitionRepository.findByApplicationTypeId(5L)).willReturn(List.of(field));
    given(
            routeTemplateRepository.insertStep(
                eq(1L),
                eq(StepType.DEPARTMENT_MANAGER),
                eq(ApprovalType.APPROVE),
                any(),
                any(),
                any()))
        .willReturn(10L);
    var expected = step(10L, 1L, StepType.DEPARTMENT_MANAGER);
    given(routeTemplateRepository.findStepById(10L)).willReturn(Optional.of(expected));

    var conditionJson = "{\"fieldName\":\"amount\",\"operator\":\">=\",\"value\":\"100000\"}";
    var result =
        service.addStep(
            5L, StepTypeDto.DEPARTMENT_MANAGER, ApprovalTypeDto.APPROVE, null, null, conditionJson);

    assertThat(result.stepType()).isEqualTo(StepTypeDto.DEPARTMENT_MANAGER);
  }

  @Test
  @DisplayName("ステップを更新できること")
  void updateStep_changes_and_returns() {
    var existing = step(10L, 1L, StepType.APPLICANT_MANAGER);
    given(routeTemplateRepository.findStepById(10L)).willReturn(Optional.of(existing));
    given(routeTemplateRepository.findByApplicationTypeId(5L))
        .willReturn(Optional.of(template(5L)));
    given(
            routeTemplateRepository.updateStep(
                eq(10L),
                eq(StepType.DEPARTMENT_MANAGER),
                eq(ApprovalType.CIRCULATION),
                any(),
                any(),
                any()))
        .willReturn(1);
    var updated =
        new RouteTemplateStep(
            10L,
            1L,
            0,
            StepType.DEPARTMENT_MANAGER,
            ApprovalType.CIRCULATION,
            null,
            null,
            null,
            NOW,
            NOW);
    given(routeTemplateRepository.findStepById(10L))
        .willReturn(Optional.of(existing))
        .willReturn(Optional.of(updated));

    var result =
        service.updateStep(
            5L, 10L, StepTypeDto.DEPARTMENT_MANAGER, ApprovalTypeDto.CIRCULATION, null, null, null);

    assertThat(result.stepType()).isEqualTo(StepTypeDto.DEPARTMENT_MANAGER);
  }

  @Test
  @DisplayName("存在しないステップを更新しようとすると例外が発生すること")
  void updateStep_throws_when_not_found() {
    given(routeTemplateRepository.findStepById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(
            () ->
                service.updateStep(
                    5L,
                    99L,
                    StepTypeDto.APPLICANT_MANAGER,
                    ApprovalTypeDto.APPROVE,
                    null,
                    null,
                    null))
        .isInstanceOf(RouteTemplateStepNotFoundException.class);
  }

  @Test
  @DisplayName("ステップを削除できること")
  void deleteStep_removes() {
    given(routeTemplateRepository.deleteStep(10L)).willReturn(1);

    service.deleteStep(10L);

    then(routeTemplateRepository).should().deleteStep(10L);
  }

  @Test
  @DisplayName("存在しないステップを削除しようとすると例外が発生すること")
  void deleteStep_throws_when_not_found() {
    given(routeTemplateRepository.deleteStep(99L)).willReturn(0);

    assertThatThrownBy(() -> service.deleteStep(99L))
        .isInstanceOf(RouteTemplateStepNotFoundException.class);
  }

  @Test
  @DisplayName("ステップの並び順を更新できること")
  void reorderSteps_updates_order() {
    service.reorderSteps(1L, List.of(3L, 1L, 2L));

    then(routeTemplateRepository).should().updateStepOrder(3L, 1L, 0);
    then(routeTemplateRepository).should().updateStepOrder(1L, 1L, 1);
    then(routeTemplateRepository).should().updateStepOrder(2L, 1L, 2);
  }

  @Nested
  @DisplayName("一覧表示データ取得")
  class LoadIndexData {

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
      given(routeTemplateRepository.findStepsByRouteTemplateId(1L))
          .willReturn(List.of(step1, step2));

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

      assertThat(result.applicationType().id()).isEqualTo(5L);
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

      assertThat(result.applicationType().id()).isEqualTo(5L);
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
}
