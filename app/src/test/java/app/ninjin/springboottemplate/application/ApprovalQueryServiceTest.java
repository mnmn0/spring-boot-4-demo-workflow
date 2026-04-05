package app.ninjin.springboottemplate.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

import app.ninjin.springboottemplate.application.application.ApprovalQueryService;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.ProxyApprovalRepository;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("承認クエリサービス")
class ApprovalQueryServiceTest {

  @Mock ApprovalRouteRepository approvalRouteRepository;
  @Mock ApplicantReferenceRepository applicantReferenceRepository;
  @Mock ProxyApprovalRepository proxyApprovalRepository;

  @InjectMocks ApprovalQueryService service;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Nested
  @DisplayName("承認待ち一覧")
  class ListPendingApprovals {

    @Test
    @DisplayName("承認待ち一覧をページネーション付きで取得できること")
    void returns_pending_approvals() {
      var row =
          new ApprovalRouteRepository.PendingApprovalRow(
              50L, 1L, "テスト申請", "経費精算", "申請者", 0, 200L, NOW);
      given(proxyApprovalRepository.findActiveByProxyUserId(eq(200L), any())).willReturn(List.of());
      given(
              approvalRouteRepository.findPendingApprovalsFiltered(
                  List.of(200L), ApprovalStepType.APPROVE, null, null, 0, 20))
          .willReturn(List.of(row));
      given(
              approvalRouteRepository.countPendingApprovalsFiltered(
                  List.of(200L), ApprovalStepType.APPROVE, null, null))
          .willReturn(1L);

      var result = service.listPendingApprovals(200L, 1);

      assertThat(result.items()).hasSize(1);
      assertThat(result.items().getFirst().applicationId()).isEqualTo(1L);
      assertThat(result.items().getFirst().isProxy()).isFalse();
    }

    @Test
    @DisplayName("代理承認分が含まれる場合、isProxy が true で元担当者名が設定されること")
    void marks_proxy_row_with_original_assignee_name() {
      Long operatorUserId = 200L;
      Long originalUserId = 300L;
      LocalDate today = LocalDate.now();
      given(proxyApprovalRepository.findActiveByProxyUserId(eq(operatorUserId), any()))
          .willReturn(
              List.of(
                  new ProxyApproval(1L, originalUserId, operatorUserId, today, today, NOW, NOW)));

      var proxyRow =
          new ApprovalRouteRepository.PendingApprovalRow(
              51L, 2L, "代理分申請", "経費精算", "申請者B", 0, originalUserId, NOW);
      given(
              approvalRouteRepository.findPendingApprovalsFiltered(
                  List.of(operatorUserId, originalUserId),
                  ApprovalStepType.APPROVE,
                  null,
                  null,
                  0,
                  20))
          .willReturn(List.of(proxyRow));
      given(
              approvalRouteRepository.countPendingApprovalsFiltered(
                  List.of(operatorUserId, originalUserId), ApprovalStepType.APPROVE, null, null))
          .willReturn(1L);
      given(applicantReferenceRepository.findUserNameById(originalUserId))
          .willReturn(Optional.of("元担当者"));

      var result = service.listPendingApprovals(operatorUserId, 1);

      assertThat(result.items()).hasSize(1);
      assertThat(result.items().getFirst().isProxy()).isTrue();
      assertThat(result.items().getFirst().originalAssigneeName()).isEqualTo("元担当者");
    }

    @Test
    @DisplayName("0以下のページ番号を指定するとページ1が使われること")
    void normalizes_page_number_to_at_least_one() {
      given(proxyApprovalRepository.findActiveByProxyUserId(eq(200L), any())).willReturn(List.of());
      given(
              approvalRouteRepository.findPendingApprovalsFiltered(
                  List.of(200L), ApprovalStepType.APPROVE, null, null, 0, 20))
          .willReturn(List.of());
      given(
              approvalRouteRepository.countPendingApprovalsFiltered(
                  List.of(200L), ApprovalStepType.APPROVE, null, null))
          .willReturn(0L);

      var result = service.listPendingApprovals(200L, 0);

      assertThat(result.currentPage()).isEqualTo(1);
    }
  }

  @Nested
  @DisplayName("回覧待ち一覧")
  class ListPendingCirculations {

    @Test
    @DisplayName("回覧待ち一覧をページネーション付きで取得できること")
    void returns_pending_circulations() {
      var row =
          new ApprovalRouteRepository.PendingApprovalRow(
              60L, 3L, "回覧申請", "情報共有", "申請者", 0, 200L, NOW);
      given(proxyApprovalRepository.findActiveByProxyUserId(eq(200L), any())).willReturn(List.of());
      given(
              approvalRouteRepository.findPendingApprovalsFiltered(
                  List.of(200L), ApprovalStepType.CIRCULATION, null, null, 0, 20))
          .willReturn(List.of(row));
      given(
              approvalRouteRepository.countPendingApprovalsFiltered(
                  List.of(200L), ApprovalStepType.CIRCULATION, null, null))
          .willReturn(1L);

      var result = service.listPendingCirculations(200L, 1);

      assertThat(result.items()).hasSize(1);
      assertThat(result.items().getFirst().applicationId()).isEqualTo(3L);
    }
  }
}
