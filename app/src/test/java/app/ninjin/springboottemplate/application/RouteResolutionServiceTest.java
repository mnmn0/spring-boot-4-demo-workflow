package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.application.application.RouteResolutionService;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.DepartmentReference;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.PositionReference;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.UserReference;
import app.ninjin.springboottemplate.application.application.port.out.RouteTemplateReferenceRepository.RouteTemplateStepReference;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import app.ninjin.springboottemplate.application.domain.RouteResolutionFailedException;
import java.util.List;
import java.util.Map;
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
class RouteResolutionServiceTest {

  @Mock ApplicantReferenceRepository applicantReferenceRepository;
  @Spy JsonMapper jsonMapper = JsonMapper.builder().build();

  @InjectMocks RouteResolutionService service;

  private UserReference applicant(Long deptId, Long posId) {
    return new UserReference(100L, "申請者", deptId, posId);
  }

  @Nested
  @DisplayName("SPECIFIC_USER ステップ")
  class SpecificUser {

    @Test
    @DisplayName("指定ユーザーIDがそのまま担当者に設定されること")
    void resolves_to_specified_user() {
      var steps =
          List.of(
              new RouteTemplateStepReference(1L, 0, "SPECIFIC_USER", "APPROVE", 200L, null, null));
      var applicantUser = applicant(10L, 1L);

      var result = service.resolve(steps, Map.of(), applicantUser);

      assertThat(result).hasSize(1);
      assertThat(result.getFirst().assigneeId()).isEqualTo(200L);
      assertThat(result.getFirst().approvalType()).isEqualTo(ApprovalStepType.APPROVE);
    }
  }

  @Nested
  @DisplayName("SPECIFIC_ROLE ステップ")
  class SpecificRole {

    @Test
    @DisplayName("申請者の部署で指定役職を持つユーザーが担当者に設定されること")
    void resolves_to_user_with_specified_position_in_department() {
      var steps =
          List.of(
              new RouteTemplateStepReference(1L, 0, "SPECIFIC_ROLE", "APPROVE", null, 5L, null));
      var applicantUser = applicant(10L, 1L);
      var manager = new UserReference(300L, "課長", 10L, 5L);
      given(applicantReferenceRepository.findUsersByDepartmentId(10L))
          .willReturn(List.of(applicantUser, manager));

      var result = service.resolve(steps, Map.of(), applicantUser);

      assertThat(result).hasSize(1);
      assertThat(result.getFirst().assigneeId()).isEqualTo(300L);
    }

    @Test
    @DisplayName("該当ユーザーが見つからない場合、例外がスローされること")
    void throws_when_no_user_with_position() {
      var steps =
          List.of(
              new RouteTemplateStepReference(1L, 0, "SPECIFIC_ROLE", "APPROVE", null, 5L, null));
      var applicantUser = applicant(10L, 1L);
      given(applicantReferenceRepository.findUsersByDepartmentId(10L))
          .willReturn(List.of(applicantUser));

      assertThatThrownBy(() -> service.resolve(steps, Map.of(), applicantUser))
          .isInstanceOf(RouteResolutionFailedException.class);
    }
  }

  @Nested
  @DisplayName("APPLICANT_MANAGER ステップ")
  class ApplicantManager {

    @Test
    @DisplayName("同部署で申請者より高い役職の中で最もレベルが低いユーザーが担当者に設定されること")
    void resolves_to_direct_manager() {
      var steps =
          List.of(
              new RouteTemplateStepReference(
                  1L, 0, "APPLICANT_MANAGER", "APPROVE", null, null, null));
      var applicantUser = applicant(10L, 1L);
      var directManager = new UserReference(200L, "課長", 10L, 2L);
      var seniorManager = new UserReference(300L, "部長", 10L, 3L);

      given(applicantReferenceRepository.findPositionById(1L))
          .willReturn(Optional.of(new PositionReference(1L, "一般社員", 1)));
      given(applicantReferenceRepository.findUsersByDepartmentId(10L))
          .willReturn(List.of(applicantUser, directManager, seniorManager));
      given(applicantReferenceRepository.findPositionById(2L))
          .willReturn(Optional.of(new PositionReference(2L, "課長", 5)));
      given(applicantReferenceRepository.findPositionById(3L))
          .willReturn(Optional.of(new PositionReference(3L, "部長", 10)));

      var result = service.resolve(steps, Map.of(), applicantUser);

      assertThat(result).hasSize(1);
      assertThat(result.getFirst().assigneeId()).isEqualTo(200L);
    }
  }

  @Nested
  @DisplayName("DEPARTMENT_MANAGER ステップ")
  class DepartmentManager {

    @Test
    @DisplayName("同部署で最も高い役職レベルのユーザーが担当者に設定されること")
    void resolves_to_highest_position_in_department() {
      var steps =
          List.of(
              new RouteTemplateStepReference(
                  1L, 0, "DEPARTMENT_MANAGER", "APPROVE", null, null, null));
      var applicantUser = applicant(10L, 1L);
      var manager = new UserReference(200L, "課長", 10L, 2L);
      var director = new UserReference(300L, "部長", 10L, 3L);

      given(applicantReferenceRepository.findUsersByDepartmentId(10L))
          .willReturn(List.of(applicantUser, manager, director));
      given(applicantReferenceRepository.findPositionById(1L))
          .willReturn(Optional.of(new PositionReference(1L, "一般社員", 1)));
      given(applicantReferenceRepository.findPositionById(2L))
          .willReturn(Optional.of(new PositionReference(2L, "課長", 5)));
      given(applicantReferenceRepository.findPositionById(3L))
          .willReturn(Optional.of(new PositionReference(3L, "部長", 10)));

      var result = service.resolve(steps, Map.of(), applicantUser);

      assertThat(result).hasSize(1);
      assertThat(result.getFirst().assigneeId()).isEqualTo(300L);
    }
  }

  @Nested
  @DisplayName("UPPER_DEPARTMENT_MANAGER ステップ")
  class UpperDepartmentManager {

    @Test
    @DisplayName("親部署で最も高い役職レベルのユーザーが担当者に設定されること")
    void resolves_to_highest_position_in_parent_department() {
      var steps =
          List.of(
              new RouteTemplateStepReference(
                  1L, 0, "UPPER_DEPARTMENT_MANAGER", "APPROVE", null, null, null));
      var applicantUser = applicant(10L, 1L);
      var parentManager = new UserReference(400L, "本部長", 5L, 4L);

      given(applicantReferenceRepository.findDepartmentById(10L))
          .willReturn(Optional.of(new DepartmentReference(10L, "開発課", 5L)));
      given(applicantReferenceRepository.findUsersByDepartmentId(5L))
          .willReturn(List.of(parentManager));
      given(applicantReferenceRepository.findPositionById(4L))
          .willReturn(Optional.of(new PositionReference(4L, "本部長", 15)));

      var result = service.resolve(steps, Map.of(), applicantUser);

      assertThat(result).hasSize(1);
      assertThat(result.getFirst().assigneeId()).isEqualTo(400L);
    }

    @Test
    @DisplayName("親部署が存在しない場合、例外がスローされること")
    void throws_when_no_parent_department() {
      var steps =
          List.of(
              new RouteTemplateStepReference(
                  1L, 0, "UPPER_DEPARTMENT_MANAGER", "APPROVE", null, null, null));
      var applicantUser = applicant(10L, 1L);

      given(applicantReferenceRepository.findDepartmentById(10L))
          .willReturn(Optional.of(new DepartmentReference(10L, "開発課", null)));

      assertThatThrownBy(() -> service.resolve(steps, Map.of(), applicantUser))
          .isInstanceOf(RouteResolutionFailedException.class);
    }
  }

  @Nested
  @DisplayName("条件分岐")
  class ConditionEvaluation {

    @Test
    @DisplayName("条件が真の場合、ステップが含まれること")
    void step_included_when_condition_is_true() {
      var conditionJson = "{\"fieldName\":\"amount\",\"operator\":\">=\",\"value\":\"100000\"}";
      var steps =
          List.of(
              new RouteTemplateStepReference(
                  1L, 0, "SPECIFIC_USER", "APPROVE", 200L, null, conditionJson));
      var formValues = Map.of("amount", "200000");
      var applicantUser = applicant(10L, 1L);

      var result = service.resolve(steps, formValues, applicantUser);

      assertThat(result).hasSize(1);
      assertThat(result.getFirst().initialStatus()).isNotEqualTo(ApprovalStepStatus.SKIPPED);
    }

    @Test
    @DisplayName("条件が偽の場合、ステップがSKIPPEDになること")
    void step_skipped_when_condition_is_false() {
      var conditionJson = "{\"fieldName\":\"amount\",\"operator\":\">=\",\"value\":\"100000\"}";
      var steps =
          List.of(
              new RouteTemplateStepReference(
                  1L, 0, "SPECIFIC_USER", "APPROVE", 200L, null, conditionJson));
      var formValues = Map.of("amount", "50000");
      var applicantUser = applicant(10L, 1L);

      var result = service.resolve(steps, formValues, applicantUser);

      assertThat(result).hasSize(1);
      assertThat(result.getFirst().initialStatus()).isEqualTo(ApprovalStepStatus.SKIPPED);
    }

    @Test
    @DisplayName("等価演算子で条件が正しく評価されること")
    void equals_operator_works() {
      var conditionJson = "{\"fieldName\":\"category\",\"operator\":\"==\",\"value\":\"urgent\"}";
      var steps =
          List.of(
              new RouteTemplateStepReference(
                  1L, 0, "SPECIFIC_USER", "APPROVE", 200L, null, conditionJson));
      var formValues = Map.of("category", "urgent");
      var applicantUser = applicant(10L, 1L);

      var result = service.resolve(steps, formValues, applicantUser);

      assertThat(result).hasSize(1);
      assertThat(result.getFirst().initialStatus()).isNotEqualTo(ApprovalStepStatus.SKIPPED);
    }
  }

  @Nested
  @DisplayName("複合シナリオ")
  class Combined {

    @Test
    @DisplayName("最初の非SKIPPEDステップがCURRENTに設定されること")
    void first_non_skipped_step_is_current() {
      var conditionJson = "{\"fieldName\":\"amount\",\"operator\":\">=\",\"value\":\"100000\"}";
      var steps =
          List.of(
              new RouteTemplateStepReference(
                  1L, 0, "SPECIFIC_USER", "APPROVE", 200L, null, conditionJson),
              new RouteTemplateStepReference(2L, 1, "SPECIFIC_USER", "APPROVE", 300L, null, null));
      var formValues = Map.of("amount", "50000");
      var applicantUser = applicant(10L, 1L);

      var result = service.resolve(steps, formValues, applicantUser);

      assertThat(result).hasSize(2);
      assertThat(result.get(0).initialStatus()).isEqualTo(ApprovalStepStatus.SKIPPED);
      assertThat(result.get(1).initialStatus()).isEqualTo(ApprovalStepStatus.CURRENT);
    }

    @Test
    @DisplayName("CIRCULATIONタイプが正しく設定されること")
    void circulation_type_is_preserved() {
      var steps =
          List.of(
              new RouteTemplateStepReference(
                  1L, 0, "SPECIFIC_USER", "CIRCULATION", 200L, null, null));
      var applicantUser = applicant(10L, 1L);

      var result = service.resolve(steps, Map.of(), applicantUser);

      assertThat(result).hasSize(1);
      assertThat(result.getFirst().approvalType()).isEqualTo(ApprovalStepType.CIRCULATION);
    }
  }
}
