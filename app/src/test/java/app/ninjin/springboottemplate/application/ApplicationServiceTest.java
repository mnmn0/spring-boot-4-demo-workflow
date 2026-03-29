package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import app.ninjin.springboottemplate.application.application.ApplicationService;
import app.ninjin.springboottemplate.application.application.RouteResolutionService;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.UserReference;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository.ApplicationTypeReference;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.application.port.out.RouteTemplateReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.RouteTemplateReferenceRepository.RouteTemplateStepReference;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationNotInDraftException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import app.ninjin.springboottemplate.application.domain.ResolvedStep;
import app.ninjin.springboottemplate.application.domain.RouteTemplateNotConfiguredException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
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
class ApplicationServiceTest {

  @Mock ApplicationRepository applicationRepository;
  @Mock ApprovalRouteRepository approvalRouteRepository;
  @Mock ApplicationTypeReferenceRepository applicationTypeReferenceRepository;
  @Mock FormFieldReferenceRepository formFieldReferenceRepository;
  @Mock RouteTemplateReferenceRepository routeTemplateReferenceRepository;
  @Mock ApplicantReferenceRepository applicantReferenceRepository;
  @Mock RouteResolutionService routeResolutionService;

  @InjectMocks ApplicationService service;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private Application draftApp(Long id, Long applicantId) {
    return new Application(id, 1L, applicantId, "テスト申請", ApplicationStatus.DRAFT, NOW, NOW);
  }

  private Application inProgressApp(Long id, Long applicantId) {
    return new Application(id, 1L, applicantId, "テスト申請", ApplicationStatus.IN_PROGRESS, NOW, NOW);
  }

  @Nested
  @DisplayName("申請作成")
  class Create {

    @Test
    @DisplayName("申請種別が有効な場合、下書き状態で作成されること")
    void creates_draft_application() {
      given(applicationTypeReferenceRepository.findById(1L))
          .willReturn(Optional.of(new ApplicationTypeReference(1L, "経費精算", null, true)));
      given(applicationRepository.insert(1L, 100L, "テスト申請")).willReturn(1L);
      given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp(1L, 100L)));

      var formValues = Map.of(10L, "テスト値");
      given(formFieldReferenceRepository.findByApplicationTypeId(1L))
          .willReturn(
              List.of(new FormFieldReference(10L, "field1", "フィールド1", "TEXT", false, null, false)));

      var result = service.create(1L, 100L, "テスト申請", formValues);

      assertThat(result.status()).isEqualTo(ApplicationStatus.DRAFT);
      then(applicationRepository).should().upsertFormValue(1L, 10L, "テスト値");
    }

    @Test
    @DisplayName("申請種別が見つからない場合、例外がスローされること")
    void throws_when_application_type_not_found() {
      given(applicationTypeReferenceRepository.findById(99L)).willReturn(Optional.empty());

      assertThatThrownBy(() -> service.create(99L, 100L, "テスト", Map.of()))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Nested
  @DisplayName("下書き保存")
  class SaveDraft {

    @Test
    @DisplayName("下書き状態の申請を保存できること")
    void saves_draft() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp(1L, 100L)));
      given(applicationRepository.updateTitleAndStatus(1L, "更新タイトル", ApplicationStatus.DRAFT))
          .willReturn(1);
      given(formFieldReferenceRepository.findByApplicationTypeId(1L))
          .willReturn(
              List.of(new FormFieldReference(10L, "field1", "フィールド1", "TEXT", false, null, false)));

      service.saveDraft(1L, 100L, "更新タイトル", Map.of(10L, "更新値"));

      then(applicationRepository).should().upsertFormValue(1L, 10L, "更新値");
    }

    @Test
    @DisplayName("他人の申請を保存しようとすると例外がスローされること")
    void throws_when_not_owner() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp(1L, 100L)));

      assertThatThrownBy(() -> service.saveDraft(1L, 999L, "タイトル", Map.of()))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Nested
  @DisplayName("申請提出")
  class Submit {

    @Test
    @DisplayName("下書き申請を提出できること")
    void submits_draft_application() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp(1L, 100L)));
      given(applicationRepository.findFormValuesByApplicationId(1L)).willReturn(List.of());
      given(formFieldReferenceRepository.findByApplicationTypeId(1L)).willReturn(List.of());
      given(routeTemplateReferenceRepository.findRouteTemplateIdByApplicationTypeId(1L))
          .willReturn(Optional.of(10L));

      var stepRef =
          new RouteTemplateStepReference(1L, 0, "SPECIFIC_USER", "APPROVE", 200L, null, null);
      given(routeTemplateReferenceRepository.findStepsByRouteTemplateId(10L))
          .willReturn(List.of(stepRef));
      given(applicantReferenceRepository.findUserById(100L))
          .willReturn(Optional.of(new UserReference(100L, "申請者", 10L, 1L)));

      var resolved =
          List.of(new ResolvedStep(0, 200L, ApprovalStepType.APPROVE, ApprovalStepStatus.CURRENT));
      given(routeResolutionService.resolve(any(), any(), any())).willReturn(resolved);
      given(approvalRouteRepository.insertRoute(1L)).willReturn(50L);

      service.submit(1L, 100L);

      then(approvalRouteRepository)
          .should()
          .insertStep(50L, 0, 200L, ApprovalStepType.APPROVE, ApprovalStepStatus.CURRENT);
      then(applicationRepository).should().updateStatus(1L, ApplicationStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("下書き状態でない申請の提出で例外がスローされること")
    void throws_when_not_draft() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(inProgressApp(1L, 100L)));

      assertThatThrownBy(() -> service.submit(1L, 100L))
          .isInstanceOf(ApplicationNotInDraftException.class);
    }

    @Test
    @DisplayName("ルートテンプレートが未設定の場合、例外がスローされること")
    void throws_when_no_route_template() {
      given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp(1L, 100L)));
      given(routeTemplateReferenceRepository.findRouteTemplateIdByApplicationTypeId(1L))
          .willReturn(Optional.empty());

      assertThatThrownBy(() -> service.submit(1L, 100L))
          .isInstanceOf(RouteTemplateNotConfiguredException.class);
    }

    @Test
    @DisplayName("申請が見つからない場合、例外がスローされること")
    void throws_when_not_found() {
      given(applicationRepository.findById(99L)).willReturn(Optional.empty());

      assertThatThrownBy(() -> service.submit(99L, 100L))
          .isInstanceOf(ApplicationNotFoundException.class);
    }
  }

  @Nested
  @DisplayName("申請一覧")
  class ListByApplicant {

    @Test
    @DisplayName("ページネーション付きで申請一覧を取得できること")
    void returns_paginated_list() {
      var statuses = Set.of(ApplicationStatus.DRAFT, ApplicationStatus.IN_PROGRESS);
      var summaryRow =
          new ApplicationRepository.ApplicationSummaryRow(1L, "テスト申請", "経費精算", "DRAFT", NOW);
      given(applicationRepository.findByApplicantId(100L, statuses, 0, 20))
          .willReturn(List.of(summaryRow));
      given(applicationRepository.countByApplicantId(100L, statuses)).willReturn(1L);

      var result = service.listByApplicant(100L, statuses, 1);

      assertThat(result.items()).hasSize(1);
      assertThat(result.currentPage()).isEqualTo(1);
      assertThat(result.totalPages()).isEqualTo(1);
    }
  }
}
