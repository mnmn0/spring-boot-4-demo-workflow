package app.ninjin.springboottemplate.master;

import static org.assertj.core.api.Assertions.assertThat;

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.application.port.out.RouteTemplateRepository;
import app.ninjin.springboottemplate.master.domain.ApprovalType;
import app.ninjin.springboottemplate.master.domain.StepType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class RouteTemplateRepositoryTest {

  @Autowired RouteTemplateRepository routeTemplateRepository;

  @Autowired ApplicationTypeRepository applicationTypeRepository;

  private Long applicationTypeId;

  @BeforeEach
  void setUp() {
    applicationTypeId = applicationTypeRepository.insert("テスト申請種別", null);
  }

  @Test
  @DisplayName("ルートテンプレートを作成して申請種別IDで取得できること")
  void insert_and_findByApplicationTypeId() {
    var id = routeTemplateRepository.insert(applicationTypeId);

    var result = routeTemplateRepository.findByApplicationTypeId(applicationTypeId);

    assertThat(result).isPresent();
    assertThat(result.get().id()).isEqualTo(id);
    assertThat(result.get().applicationTypeId()).isEqualTo(applicationTypeId);
  }

  @Test
  @DisplayName("存在しない申請種別IDの場合、空のOptionalを返すこと")
  void findByApplicationTypeId_returns_empty_when_not_found() {
    assertThat(routeTemplateRepository.findByApplicationTypeId(99999L)).isEmpty();
  }

  @Test
  @DisplayName("申請種別IDでルートテンプレートの存在確認ができること")
  void existsByApplicationTypeId() {
    assertThat(routeTemplateRepository.existsByApplicationTypeId(applicationTypeId)).isFalse();

    routeTemplateRepository.insert(applicationTypeId);

    assertThat(routeTemplateRepository.existsByApplicationTypeId(applicationTypeId)).isTrue();
  }

  @Test
  @DisplayName("ステップを追加してルートテンプレートIDで取得できること")
  void insertStep_and_findStepsByRouteTemplateId() {
    var templateId = routeTemplateRepository.insert(applicationTypeId);

    var stepId =
        routeTemplateRepository.insertStep(
            templateId, StepType.APPLICANT_MANAGER, ApprovalType.APPROVE, null, null, null);

    var steps = routeTemplateRepository.findStepsByRouteTemplateId(templateId);
    assertThat(steps).hasSize(1);
    assertThat(steps.getFirst().id()).isEqualTo(stepId);
    assertThat(steps.getFirst().stepType()).isEqualTo(StepType.APPLICANT_MANAGER);
    assertThat(steps.getFirst().approvalType()).isEqualTo(ApprovalType.APPROVE);
    assertThat(steps.getFirst().assigneeUserId()).isNull();
    assertThat(steps.getFirst().condition()).isNull();
  }

  @Test
  @DisplayName("SPECIFIC_USERステップでassigneeUserIdが保存されること")
  void insertStep_with_assignee_user_id() {
    var templateId = routeTemplateRepository.insert(applicationTypeId);

    var stepId =
        routeTemplateRepository.insertStep(
            templateId, StepType.SPECIFIC_USER, ApprovalType.APPROVE, 42L, null, null);

    var step = routeTemplateRepository.findStepById(stepId);
    assertThat(step).isPresent();
    assertThat(step.get().assigneeUserId()).isEqualTo(42L);
  }

  @Test
  @DisplayName("SPECIFIC_ROLEステップでassigneePositionIdが保存されること")
  void insertStep_with_assignee_position_id() {
    var templateId = routeTemplateRepository.insert(applicationTypeId);

    var stepId =
        routeTemplateRepository.insertStep(
            templateId, StepType.SPECIFIC_ROLE, ApprovalType.CIRCULATION, null, 7L, null);

    var step = routeTemplateRepository.findStepById(stepId);
    assertThat(step).isPresent();
    assertThat(step.get().assigneePositionId()).isEqualTo(7L);
    assertThat(step.get().approvalType()).isEqualTo(ApprovalType.CIRCULATION);
  }

  @Test
  @DisplayName("条件分岐JSONが保存・取得できること")
  void insertStep_with_condition_json() {
    var templateId = routeTemplateRepository.insert(applicationTypeId);
    var conditionJson = "{\"fieldName\":\"amount\",\"operator\":\">=\",\"value\":\"100000\"}";

    var stepId =
        routeTemplateRepository.insertStep(
            templateId,
            StepType.DEPARTMENT_MANAGER,
            ApprovalType.APPROVE,
            null,
            null,
            conditionJson);

    var step = routeTemplateRepository.findStepById(stepId);
    assertThat(step).isPresent();
    assertThat(step.get().condition()).isNotNull();
    assertThat(step.get().condition().fieldName()).isEqualTo("amount");
    assertThat(step.get().condition().operator()).isEqualTo(">=");
    assertThat(step.get().condition().value()).isEqualTo("100000");
  }

  @Test
  @DisplayName("ステップを更新できること")
  void updateStep_changes_step() {
    var templateId = routeTemplateRepository.insert(applicationTypeId);
    var stepId =
        routeTemplateRepository.insertStep(
            templateId, StepType.APPLICANT_MANAGER, ApprovalType.APPROVE, null, null, null);

    var affected =
        routeTemplateRepository.updateStep(
            stepId, StepType.DEPARTMENT_MANAGER, ApprovalType.CIRCULATION, null, null, null);

    assertThat(affected).isEqualTo(1);
    var updated = routeTemplateRepository.findStepById(stepId);
    assertThat(updated).isPresent();
    assertThat(updated.get().stepType()).isEqualTo(StepType.DEPARTMENT_MANAGER);
    assertThat(updated.get().approvalType()).isEqualTo(ApprovalType.CIRCULATION);
  }

  @Test
  @DisplayName("ステップを削除できること")
  void deleteStep_removes_step() {
    var templateId = routeTemplateRepository.insert(applicationTypeId);
    var stepId =
        routeTemplateRepository.insertStep(
            templateId, StepType.APPLICANT_MANAGER, ApprovalType.APPROVE, null, null, null);

    var affected = routeTemplateRepository.deleteStep(stepId);

    assertThat(affected).isEqualTo(1);
    assertThat(routeTemplateRepository.findStepById(stepId)).isEmpty();
  }

  @Test
  @DisplayName("ステップ数をカウントできること")
  void countStepsByRouteTemplateId() {
    var templateId = routeTemplateRepository.insert(applicationTypeId);

    assertThat(routeTemplateRepository.countStepsByRouteTemplateId(templateId)).isZero();

    routeTemplateRepository.insertStep(
        templateId, StepType.APPLICANT_MANAGER, ApprovalType.APPROVE, null, null, null);
    routeTemplateRepository.insertStep(
        templateId, StepType.DEPARTMENT_MANAGER, ApprovalType.APPROVE, null, null, null);

    assertThat(routeTemplateRepository.countStepsByRouteTemplateId(templateId)).isEqualTo(2);
  }

  @Test
  @DisplayName("ステップの並び順を更新できること")
  void updateStepOrder_changes_order() {
    var templateId = routeTemplateRepository.insert(applicationTypeId);
    var stepId1 =
        routeTemplateRepository.insertStep(
            templateId, StepType.APPLICANT_MANAGER, ApprovalType.APPROVE, null, null, null);
    var stepId2 =
        routeTemplateRepository.insertStep(
            templateId, StepType.DEPARTMENT_MANAGER, ApprovalType.APPROVE, null, null, null);

    routeTemplateRepository.updateStepOrder(stepId1, templateId, 1);
    routeTemplateRepository.updateStepOrder(stepId2, templateId, 0);

    var steps = routeTemplateRepository.findStepsByRouteTemplateId(templateId);
    assertThat(steps.get(0).id()).isEqualTo(stepId2);
    assertThat(steps.get(1).id()).isEqualTo(stepId1);
  }

  @Test
  @DisplayName("step_orderが自動で連番になること")
  void insertStep_auto_increments_step_order() {
    var templateId = routeTemplateRepository.insert(applicationTypeId);

    routeTemplateRepository.insertStep(
        templateId, StepType.APPLICANT_MANAGER, ApprovalType.APPROVE, null, null, null);
    routeTemplateRepository.insertStep(
        templateId, StepType.DEPARTMENT_MANAGER, ApprovalType.APPROVE, null, null, null);

    var steps = routeTemplateRepository.findStepsByRouteTemplateId(templateId);
    assertThat(steps.get(0).stepOrder()).isZero();
    assertThat(steps.get(1).stepOrder()).isEqualTo(1);
  }
}
