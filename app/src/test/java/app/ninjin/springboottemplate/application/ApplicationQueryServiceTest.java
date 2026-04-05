package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.application.application.ApplicationQueryService;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationDetailDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApprovalRouteDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApprovalStepDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApprovalStepStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApprovalStepTypeDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.EditFormDataDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.NewFormDataDto;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository.ApplicationTypeReference;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalActionRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalActionRepository.ApprovalActionSummary;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationFormValue;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalActionType;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("申請クエリサービス")
class ApplicationQueryServiceTest {

  @Mock ApplicationRepository applicationRepository;
  @Mock ApprovalRouteRepository approvalRouteRepository;
  @Mock ApprovalActionRepository approvalActionRepository;
  @Mock ApplicationTypeReferenceRepository applicationTypeReferenceRepository;
  @Mock FormFieldReferenceRepository formFieldReferenceRepository;
  @Mock ApplicantReferenceRepository applicantReferenceRepository;

  @InjectMocks ApplicationQueryService service;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private Application draftApp(Long id, Long applicantId) {
    return new Application(id, 1L, applicantId, "テスト申請", ApplicationStatus.DRAFT, NOW, NOW);
  }

  private Application inProgressApp(Long id, Long applicantId) {
    return new Application(id, 1L, applicantId, "テスト申請", ApplicationStatus.IN_PROGRESS, NOW, NOW);
  }

  private ApplicationDto inProgressAppDto(Long id, Long applicantId) {
    return new ApplicationDto(
        id, 1L, applicantId, "テスト申請", ApplicationStatusDto.IN_PROGRESS, NOW, NOW);
  }

  private ApplicationDto sentBackAppDto(Long id, Long applicantId) {
    return new ApplicationDto(
        id, 1L, applicantId, "テスト申請", ApplicationStatusDto.SENT_BACK, NOW, NOW);
  }

  @Nested
  @DisplayName("申請詳細取得")
  class FindDetailById {

    @Test
    @DisplayName("申請詳細を正しく組み立てて返すこと")
    void returns_application_detail() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));
      given(applicationTypeReferenceRepository.findById(1L))
          .willReturn(Optional.of(new ApplicationTypeReference(1L, "経費精算", null, true)));
      given(applicantReferenceRepository.findUserNameById(100L)).willReturn(Optional.of("申請者太郎"));
      given(applicationRepository.findFormValuesByApplicationId(1L)).willReturn(List.of());
      given(formFieldReferenceRepository.findByApplicationTypeId(1L)).willReturn(List.of());
      given(approvalRouteRepository.findRouteByApplicationId(1L))
          .willReturn(Optional.of(new ApprovalRoute(10L, 1L, NOW)));

      var step =
          new ApprovalStep(
              50L, 10L, 0, 200L, ApprovalStepType.APPROVE, ApprovalStepStatus.CURRENT, NOW, NOW);
      given(approvalRouteRepository.findStepsByRouteId(10L)).willReturn(List.of(step));
      given(applicantReferenceRepository.findUserNameById(200L)).willReturn(Optional.of("承認者花子"));
      given(approvalActionRepository.findByApplicationId(1L)).willReturn(List.of());

      var result = service.findDetailById(1L);

      assertThat(result.application().id()).isEqualTo(1L);
      assertThat(result.applicationTypeName()).isEqualTo("経費精算");
      assertThat(result.applicantName()).isEqualTo("申請者太郎");
      assertThat(result.approvalSteps()).hasSize(1);
      assertThat(result.stepAssigneeNames()).containsEntry(50L, "承認者花子");
      assertThat(result.approvalActions()).isEmpty();
    }

    @Test
    @DisplayName("承認操作履歴を含む申請詳細を返すこと")
    void returns_detail_with_approval_actions() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));
      given(applicationTypeReferenceRepository.findById(1L))
          .willReturn(Optional.of(new ApplicationTypeReference(1L, "経費精算", null, true)));
      given(applicantReferenceRepository.findUserNameById(100L)).willReturn(Optional.of("申請者太郎"));
      given(applicationRepository.findFormValuesByApplicationId(1L)).willReturn(List.of());
      given(formFieldReferenceRepository.findByApplicationTypeId(1L)).willReturn(List.of());
      given(approvalRouteRepository.findRouteByApplicationId(1L))
          .willReturn(Optional.of(new ApprovalRoute(10L, 1L, NOW)));
      given(approvalRouteRepository.findStepsByRouteId(10L)).willReturn(List.of());

      var actionSummary =
          new ApprovalActionSummary(0, "承認者花子", ApprovalActionType.APPROVE, "承認します", NOW);
      given(approvalActionRepository.findByApplicationId(1L)).willReturn(List.of(actionSummary));

      var result = service.findDetailById(1L);

      assertThat(result.approvalActions()).hasSize(1);
      assertThat(result.approvalActions().getFirst().actorName()).isEqualTo("承認者花子");
      assertThat(result.approvalActions().getFirst().actionType().name()).isEqualTo("APPROVE");
      assertThat(result.approvalActions().getFirst().comment()).isEqualTo("承認します");
    }

    @Test
    @DisplayName("申請が見つからない場合、例外がスローされること")
    void throws_when_not_found() {
      given(applicationRepository.findById(99L)).willReturn(Optional.empty());

      assertThatThrownBy(() -> service.findDetailById(99L))
          .isInstanceOf(ApplicationNotFoundException.class);
    }
  }

  @Nested
  @DisplayName("ApplicationDetailDto のビュー判定メソッド")
  class DetailViewMethods {

    @Test
    @DisplayName("現在のステップの担当者の場合、canApprove が true を返すこと")
    void canApprove_returns_true_when_assignee() {
      var step =
          new ApprovalStepDto(
              50L,
              10L,
              0,
              200L,
              ApprovalStepTypeDto.APPROVE,
              ApprovalStepStatusDto.CURRENT,
              NOW,
              NOW);
      var detail =
          new ApplicationDetailDto(
              inProgressAppDto(1L, 100L),
              "経費精算",
              "申請者",
              List.of(),
              new ApprovalRouteDto(10L, 1L, NOW),
              List.of(step),
              java.util.Map.of(50L, "承認者"),
              List.of());

      assertThat(detail.canApprove(200L)).isTrue();
    }

    @Test
    @DisplayName("担当者でない場合、canApprove が false を返すこと")
    void canApprove_returns_false_when_not_assignee() {
      var step =
          new ApprovalStepDto(
              50L,
              10L,
              0,
              200L,
              ApprovalStepTypeDto.APPROVE,
              ApprovalStepStatusDto.CURRENT,
              NOW,
              NOW);
      var detail =
          new ApplicationDetailDto(
              inProgressAppDto(1L, 100L),
              "経費精算",
              "申請者",
              List.of(),
              new ApprovalRouteDto(10L, 1L, NOW),
              List.of(step),
              java.util.Map.of(50L, "承認者"),
              List.of());

      assertThat(detail.canApprove(999L)).isFalse();
    }

    @Test
    @DisplayName("差し戻し申請の申請者の場合、canResubmit が true を返すこと")
    void canResubmit_returns_true_for_applicant_of_sent_back() {
      var detail =
          new ApplicationDetailDto(
              sentBackAppDto(1L, 100L),
              "経費精算",
              "申請者",
              List.of(),
              null,
              List.of(),
              java.util.Map.of(),
              List.of());

      assertThat(detail.canResubmit(100L)).isTrue();
    }

    @Test
    @DisplayName("差し戻し申請の申請者でない場合、canResubmit が false を返すこと")
    void canResubmit_returns_false_for_non_applicant() {
      var detail =
          new ApplicationDetailDto(
              sentBackAppDto(1L, 100L),
              "経費精算",
              "申請者",
              List.of(),
              null,
              List.of(),
              java.util.Map.of(),
              List.of());

      assertThat(detail.canResubmit(999L)).isFalse();
    }

    @Test
    @DisplayName("現在のステップの承認種別名を取得できること")
    void currentStepType_returns_type_name() {
      var step =
          new ApprovalStepDto(
              50L,
              10L,
              0,
              200L,
              ApprovalStepTypeDto.APPROVE,
              ApprovalStepStatusDto.CURRENT,
              NOW,
              NOW);
      var detail =
          new ApplicationDetailDto(
              inProgressAppDto(1L, 100L),
              "経費精算",
              "申請者",
              List.of(),
              new ApprovalRouteDto(10L, 1L, NOW),
              List.of(step),
              java.util.Map.of(50L, "承認者"),
              List.of());

      assertThat(detail.currentStepType(200L)).isEqualTo("APPROVE");
      assertThat(detail.currentStepOrder(200L)).isEqualTo(0);
    }

    @Test
    @DisplayName("担当者でない場合、currentStepType が null を返すこと")
    void currentStepType_returns_null_when_not_assignee() {
      var step =
          new ApprovalStepDto(
              50L,
              10L,
              0,
              200L,
              ApprovalStepTypeDto.APPROVE,
              ApprovalStepStatusDto.CURRENT,
              NOW,
              NOW);
      var detail =
          new ApplicationDetailDto(
              inProgressAppDto(1L, 100L),
              "経費精算",
              "申請者",
              List.of(),
              new ApprovalRouteDto(10L, 1L, NOW),
              List.of(step),
              java.util.Map.of(50L, "承認者"),
              List.of());

      assertThat(detail.currentStepType(999L)).isNull();
      assertThat(detail.currentStepOrder(999L)).isEqualTo(-1);
    }
  }

  @Nested
  @DisplayName("申請一覧")
  class ListByApplicant {

    @Test
    @DisplayName("statusがnullの場合、デフォルトのDRAFT/IN_PROGRESSでページネーション付き一覧を取得できること")
    void returns_paginated_list_with_default_statuses_when_null() {
      var domainStatuses = Set.of(ApplicationStatus.DRAFT, ApplicationStatus.IN_PROGRESS);
      var summaryRow =
          new ApplicationRepository.ApplicationSummaryRow(1L, "テスト申請", "経費精算", "DRAFT", NOW);
      given(
              applicationRepository.findByApplicantIdFiltered(
                  100L, domainStatuses, null, null, null, 0, 20))
          .willReturn(List.of(summaryRow));
      given(
              applicationRepository.countByApplicantIdFiltered(
                  100L, domainStatuses, null, null, null))
          .willReturn(1L);

      var result = service.listByApplicant(100L, null, null, null, null, 1);

      assertThat(result.items()).hasSize(1);
      assertThat(result.currentPage()).isEqualTo(1);
      assertThat(result.totalPages()).isEqualTo(1);
    }

    @Test
    @DisplayName("status名が指定された場合、そのステータスのみでフィルタすること")
    void uses_specified_status() {
      var domainStatuses = Set.of(ApplicationStatus.APPROVED);
      given(
              applicationRepository.findByApplicantIdFiltered(
                  100L, domainStatuses, null, null, null, 0, 20))
          .willReturn(List.of());
      given(
              applicationRepository.countByApplicantIdFiltered(
                  100L, domainStatuses, null, null, null))
          .willReturn(0L);

      var result = service.listByApplicant(100L, "APPROVED", null, null, null, 1);

      assertThat(result.items()).isEmpty();
    }

    @Test
    @DisplayName("statusが無効な値の場合、デフォルトステータスでフィルタすること")
    void falls_back_to_default_when_invalid_status() {
      var domainStatuses = Set.of(ApplicationStatus.DRAFT, ApplicationStatus.IN_PROGRESS);
      given(
              applicationRepository.findByApplicantIdFiltered(
                  100L, domainStatuses, null, null, null, 0, 20))
          .willReturn(List.of());
      given(
              applicationRepository.countByApplicantIdFiltered(
                  100L, domainStatuses, null, null, null))
          .willReturn(0L);

      var result = service.listByApplicant(100L, "INVALID", null, null, null, 1);

      assertThat(result.items()).isEmpty();
    }
  }

  @Nested
  @DisplayName("新規申請フォームデータ取得")
  class GetNewFormData {

    @Test
    @DisplayName("申請種別 ID 指定時、該当種別のフィールドを返すこと")
    void returns_fields_for_specified_type() {
      var types =
          List.of(
              new ApplicationTypeReference(1L, "経費精算", null, true),
              new ApplicationTypeReference(2L, "休暇申請", null, true));
      given(applicationTypeReferenceRepository.findAllEnabled()).willReturn(types);
      given(formFieldReferenceRepository.findByApplicationTypeId(2L))
          .willReturn(
              List.of(new FormFieldReference(20L, "reason", "理由", "TEXT", true, null, false)));

      NewFormDataDto result = service.getNewFormData(2L);

      assertThat(result.applicationTypes()).hasSize(2);
      assertThat(result.selectedTypeId()).isEqualTo(2L);
      assertThat(result.formFields()).hasSize(1);
      assertThat(result.formFields().getFirst().fieldName()).isEqualTo("reason");
    }

    @Test
    @DisplayName("申請種別 ID 未指定時、最初の種別を選択すること")
    void selects_first_type_when_null() {
      var types = List.of(new ApplicationTypeReference(1L, "経費精算", null, true));
      given(applicationTypeReferenceRepository.findAllEnabled()).willReturn(types);
      given(formFieldReferenceRepository.findByApplicationTypeId(1L)).willReturn(List.of());

      NewFormDataDto result = service.getNewFormData(null);

      assertThat(result.selectedTypeId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("有効な申請種別がない場合、空データを返すこと")
    void returns_empty_when_no_types() {
      given(applicationTypeReferenceRepository.findAllEnabled()).willReturn(List.of());

      NewFormDataDto result = service.getNewFormData(null);

      assertThat(result.applicationTypes()).isEmpty();
      assertThat(result.formFields()).isEmpty();
      assertThat(result.selectedTypeId()).isNull();
    }
  }

  @Nested
  @DisplayName("編集フォームデータ取得")
  class GetEditFormData {

    @Test
    @DisplayName("所有者の申請の編集フォームデータを返すこと")
    void returns_edit_form_data() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp(1L, 100L)));
      given(applicationTypeReferenceRepository.findById(1L))
          .willReturn(Optional.of(new ApplicationTypeReference(1L, "経費精算", null, true)));
      given(formFieldReferenceRepository.findByApplicationTypeId(1L))
          .willReturn(
              List.of(new FormFieldReference(10L, "amount", "金額", "NUMBER", true, null, false)));
      given(applicationRepository.findFormValuesByApplicationId(1L))
          .willReturn(List.of(new ApplicationFormValue(1L, 1L, 10L, "5000", NOW)));

      EditFormDataDto result = service.getEditFormData(1L, 100L);

      assertThat(result.application().id()).isEqualTo(1L);
      assertThat(result.applicationTypeName()).isEqualTo("経費精算");
      assertThat(result.formFields()).hasSize(1);
      assertThat(result.formValueMap()).containsEntry(10L, "5000");
    }

    @Test
    @DisplayName("他人の申請を取得しようとすると例外がスローされること")
    void throws_when_not_owner() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp(1L, 100L)));

      assertThatThrownBy(() -> service.getEditFormData(1L, 999L))
          .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("申請が見つからない場合、例外がスローされること")
    void throws_when_not_found() {
      given(applicationRepository.findById(99L)).willReturn(Optional.empty());

      assertThatThrownBy(() -> service.getEditFormData(99L, 100L))
          .isInstanceOf(ApplicationNotFoundException.class);
    }
  }
}
