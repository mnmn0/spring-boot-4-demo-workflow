package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.ApprovalQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalPageDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.PendingApprovalSummaryDto;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository.PendingApprovalRow;
import app.ninjin.springboottemplate.application.application.port.out.ProxyApprovalRepository;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 承認操作の参照系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ApprovalQueryService implements ApprovalQueryUseCase {

  private static final int PAGE_SIZE = 20;
  private static final ZoneId DEFAULT_ZONE_ID = ZoneId.systemDefault();

  private final ApprovalRouteRepository approvalRouteRepository;
  private final ApplicantReferenceRepository applicantReferenceRepository;
  private final ProxyApprovalRepository proxyApprovalRepository;

  @Override
  public PendingApprovalPageDto listPendingApprovals(
      Long userId, @Nullable Long applicationTypeId, @Nullable String applicantName, int page) {
    return listPending(userId, ApprovalStepType.APPROVE, applicationTypeId, applicantName, page);
  }

  @Override
  public PendingApprovalPageDto listPendingCirculations(Long userId, int page) {
    return listPending(userId, ApprovalStepType.CIRCULATION, null, null, page);
  }

  private PendingApprovalPageDto listPending(
      Long userId,
      ApprovalStepType approvalType,
      @Nullable Long applicationTypeId,
      @Nullable String applicantName,
      int page) {
    int safePage = Math.max(1, page);
    int offset = (safePage - 1) * PAGE_SIZE;

    List<Long> assigneeIds = buildAssigneeIds(userId);

    List<PendingApprovalRow> rows =
        approvalRouteRepository.findPendingApprovalsFiltered(
            assigneeIds, approvalType, applicationTypeId, applicantName, offset, PAGE_SIZE);
    long totalCount =
        approvalRouteRepository.countPendingApprovalsFiltered(
            assigneeIds, approvalType, applicationTypeId, applicantName);
    int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);

    Set<Long> proxyOriginalUserIds =
        assigneeIds.stream().filter(id -> !id.equals(userId)).collect(Collectors.toSet());

    List<PendingApprovalSummaryDto> items =
        rows.stream()
            .map(
                row -> {
                  boolean isProxy = proxyOriginalUserIds.contains(row.assigneeId());
                  String originalAssigneeName =
                      isProxy
                          ? applicantReferenceRepository
                              .findUserNameById(row.assigneeId())
                              .orElse("不明")
                          : null;
                  return new PendingApprovalSummaryDto(
                      row.stepId(),
                      row.applicationId(),
                      row.title(),
                      row.applicationTypeName(),
                      row.applicantName(),
                      row.stepOrder(),
                      isProxy,
                      originalAssigneeName,
                      row.createdAt());
                })
            .toList();

    return new PendingApprovalPageDto(items, totalCount, safePage, Math.max(1, totalPages));
  }

  private List<Long> buildAssigneeIds(Long userId) {
    List<Long> assigneeIds = new ArrayList<>();
    assigneeIds.add(userId);

    List<ProxyApproval> activeProxies =
        proxyApprovalRepository.findActiveByProxyUserId(userId, LocalDate.now(DEFAULT_ZONE_ID));
    for (ProxyApproval proxy : activeProxies) {
      assigneeIds.add(proxy.originalUserId());
    }

    return assigneeIds;
  }
}
