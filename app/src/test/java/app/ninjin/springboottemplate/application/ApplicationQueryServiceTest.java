package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.application.application.ApplicationQueryService;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.ApplicationDetail;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.EditFormData;
import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase.NewFormData;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository.ApplicationTypeReference;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationFormValue;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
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

  private Application sentBackApp(Long id, Long applicantId) {
    return new Application(id, 1L, applicantId, "テスト申請", ApplicationStatus.SENT_BACK, NOW, NOW);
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

      var result = service.findDetailById(1L);

      assertThat(result.application().id()).isEqualTo(1L);
      assertThat(result.applicationTypeName()).isEqualTo("経費精算");
      assertThat(result.applicantName()).isEqualTo("申請者太郎");
      assertThat(result.approvalSteps()).hasSize(1);
      assertThat(result.stepAssigneeNames()).containsEntry(50L, "承認者花子");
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
  @DisplayName("ApplicationDetail のビュー判定メソッド")
  class DetailViewMethods {

    @Test
    @DisplayName("現在のステップの担当者の場合、canApprove が true を返すこと")
    void canApprove_returns_true_when_assignee() {
      var step =
          new ApprovalStep(
              50L, 10L, 0, 200L, ApprovalStepType.APPROVE, ApprovalStepStatus.CURRENT, NOW, NOW);
      var detail =
          new ApplicationDetail(
              inProgressApp(1L, 100L),
              "経費精算",
              "申請者",
              List.of(),
              new ApprovalRoute(10L, 1L, NOW),
              List.of(step),
              java.util.Map.of(50L, "承認者"));

      assertThat(detail.canApprove(200L)).isTrue();
    }

    @Test
    @DisplayName("担当者でない場合、canApprove が false を返すこと")
    void canApprove_returns_false_when_not_assignee() {
      var step =
          new ApprovalStep(
              50L, 10L, 0, 200L, ApprovalStepType.APPROVE, ApprovalStepStatus.CURRENT, NOW, NOW);
      var detail =
          new ApplicationDetail(
              inProgressApp(1L, 100L),
              "経費精算",
              "申請者",
              List.of(),
              new ApprovalRoute(10L, 1L, NOW),
              List.of(step),
              java.util.Map.of(50L, "承認者"));

      assertThat(detail.canApprove(999L)).isFalse();
    }

    @Test
    @DisplayName("差し戻し申請の申請者の場合、canResubmit が true を返すこと")
    void canResubmit_returns_true_for_applicant_of_sent_back() {
      var detail =
          new ApplicationDetail(
              sentBackApp(1L, 100L), "経費精算", "申請者", List.of(), null, List.of(), java.util.Map.of());

      assertThat(detail.canResubmit(100L)).isTrue();
    }

    @Test
    @DisplayName("差し戻し申請の申請者でない場合、canResubmit が false を返すこと")
    void canResubmit_returns_false_for_non_applicant() {
      var detail =
          new ApplicationDetail(
              sentBackApp(1L, 100L), "経費精算", "申請者", List.of(), null, List.of(), java.util.Map.of());

      assertThat(detail.canResubmit(999L)).isFalse();
    }

    @Test
    @DisplayName("現在のステップの承認種別名を取得できること")
    void currentStepType_returns_type_name() {
      var step =
          new ApprovalStep(
              50L, 10L, 0, 200L, ApprovalStepType.APPROVE, ApprovalStepStatus.CURRENT, NOW, NOW);
      var detail =
          new ApplicationDetail(
              inProgressApp(1L, 100L),
              "経費精算",
              "申請者",
              List.of(),
              new ApprovalRoute(10L, 1L, NOW),
              List.of(step),
              java.util.Map.of(50L, "承認者"));

      assertThat(detail.currentStepType(200L)).isEqualTo("APPROVE");
      assertThat(detail.currentStepOrder(200L)).isEqualTo(0);
    }

    @Test
    @DisplayName("担当者でない場合、currentStepType が null を返すこと")
    void currentStepType_returns_null_when_not_assignee() {
      var step =
          new ApprovalStep(
              50L, 10L, 0, 200L, ApprovalStepType.APPROVE, ApprovalStepStatus.CURRENT, NOW, NOW);
      var detail =
          new ApplicationDetail(
              inProgressApp(1L, 100L),
              "経費精算",
              "申請者",
              List.of(),
              new ApprovalRoute(10L, 1L, NOW),
              List.of(step),
              java.util.Map.of(50L, "承認者"));

      assertThat(detail.currentStepType(999L)).isNull();
      assertThat(detail.currentStepOrder(999L)).isEqualTo(-1);
    }
  }

  @Nested
  @DisplayName("申請一覧")
  class ListByApplicant {

    @Test
    @DisplayName("status が null の場合、デフォルトの DRAFT/IN_PROGRESS でフィルタすること")
    void uses_default_statuses_when_null() {
      var defaultStatuses = Set.of(ApplicationStatus.DRAFT, ApplicationStatus.IN_PROGRESS);
      var summaryRow =
          new ApplicationRepository.ApplicationSummaryRow(1L, "テスト申請", "経費精算", "DRAFT", NOW);
      given(applicationRepository.findByApplicantId(100L, defaultStatuses, 0, 20))
          .willReturn(List.of(summaryRow));
      given(applicationRepository.countByApplicantId(100L, defaultStatuses)).willReturn(1L);

      var result = service.listByApplicant(100L, null, 1);

      assertThat(result.items()).hasSize(1);
      assertThat(result.currentPage()).isEqualTo(1);
      assertThat(result.totalPages()).isEqualTo(1);
    }

    @Test
    @DisplayName("status が指定された場合、そのステータスでフィルタすること")
    void uses_specified_status() {
      var statuses = Set.of(ApplicationStatus.APPROVED);
      given(applicationRepository.findByApplicantId(100L, statuses, 0, 20)).willReturn(List.of());
      given(applicationRepository.countByApplicantId(100L, statuses)).willReturn(0L);

      var result = service.listByApplicant(100L, "APPROVED", 1);

      assertThat(result.items()).isEmpty();
    }

    @Test
    @DisplayName("status が無効な文字列の場合、デフォルトステータスでフィルタすること")
    void falls_back_to_default_when_invalid_status() {
      var defaultStatuses = Set.of(ApplicationStatus.DRAFT, ApplicationStatus.IN_PROGRESS);
      given(applicationRepository.findByApplicantId(100L, defaultStatuses, 0, 20))
          .willReturn(List.of());
      given(applicationRepository.countByApplicantId(100L, defaultStatuses)).willReturn(0L);

      var result = service.listByApplicant(100L, "INVALID_STATUS", 1);

      assertThat(result.items()).isEmpty();
    }

    @Test
    @DisplayName("status が空文字列の場合、デフォルトステータスでフィルタすること")
    void falls_back_to_default_when_blank_status() {
      var defaultStatuses = Set.of(ApplicationStatus.DRAFT, ApplicationStatus.IN_PROGRESS);
      given(applicationRepository.findByApplicantId(100L, defaultStatuses, 0, 20))
          .willReturn(List.of());
      given(applicationRepository.countByApplicantId(100L, defaultStatuses)).willReturn(0L);

      var result = service.listByApplicant(100L, "", 1);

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

      NewFormData result = service.getNewFormData(2L);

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

      NewFormData result = service.getNewFormData(null);

      assertThat(result.selectedTypeId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("有効な申請種別がない場合、空データを返すこと")
    void returns_empty_when_no_types() {
      given(applicationTypeReferenceRepository.findAllEnabled()).willReturn(List.of());

      NewFormData result = service.getNewFormData(null);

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

      EditFormData result = service.getEditFormData(1L, 100L);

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

  @Nested
  @DisplayName("EditFormData.canEdit() の判定")
  class EditFormDataCanEdit {

    @Test
    @DisplayName("DRAFT ステータスの場合、canEdit が true を返すこと")
    void returns_true_when_draft() {
      var data = new EditFormData(draftApp(1L, 100L), "経費精算", List.of(), java.util.Map.of());
      assertThat(data.canEdit()).isTrue();
    }

    @Test
    @DisplayName("SENT_BACK ステータスの場合、canEdit が true を返すこと")
    void returns_true_when_sent_back() {
      var data = new EditFormData(sentBackApp(1L, 100L), "経費精算", List.of(), java.util.Map.of());
      assertThat(data.canEdit()).isTrue();
    }

    @Test
    @DisplayName("IN_PROGRESS ステータスの場合、canEdit が false を返すこと")
    void returns_false_when_in_progress() {
      var data = new EditFormData(inProgressApp(1L, 100L), "経費精算", List.of(), java.util.Map.of());
      assertThat(data.canEdit()).isFalse();
    }
  }
}
