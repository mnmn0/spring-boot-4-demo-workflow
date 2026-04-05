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
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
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

  @Test
  @DisplayName("承認待ち一覧をページネーション付きで取得できること")
  void returns_pending_approvals() {
    var row =
        new ApprovalRouteRepository.PendingApprovalRow(
            50L, 1L, "テスト申請", "経費精算", "申請者", 0, 200L, NOW);
    given(proxyApprovalRepository.findActiveByProxyUserId(eq(200L), any())).willReturn(List.of());
    given(
            approvalRouteRepository.findPendingApprovals(
                List.of(200L), ApprovalStepType.APPROVE, 0, 20))
        .willReturn(List.of(row));
    given(approvalRouteRepository.countPendingApprovals(List.of(200L), ApprovalStepType.APPROVE))
        .willReturn(1L);

    var result = service.listPendingApprovals(200L, 1);

    assertThat(result.items()).hasSize(1);
    assertThat(result.items().getFirst().applicationId()).isEqualTo(1L);
    assertThat(result.items().getFirst().isProxy()).isFalse();
  }

  @Test
  @DisplayName("回覧待ち一覧をページネーション付きで取得できること")
  void returns_pending_circulations() {
    var row =
        new ApprovalRouteRepository.PendingApprovalRow(
            51L, 2L, "回覧申請", "社内回覧", "申請者", 0, 200L, NOW);
    given(proxyApprovalRepository.findActiveByProxyUserId(eq(200L), any())).willReturn(List.of());
    given(
            approvalRouteRepository.findPendingApprovals(
                List.of(200L), ApprovalStepType.CIRCULATION, 0, 20))
        .willReturn(List.of(row));
    given(
            approvalRouteRepository.countPendingApprovals(
                List.of(200L), ApprovalStepType.CIRCULATION))
        .willReturn(1L);

    var result = service.listPendingCirculations(200L, 1);

    assertThat(result.items()).hasSize(1);
    assertThat(result.items().getFirst().applicationId()).isEqualTo(2L);
  }
}
