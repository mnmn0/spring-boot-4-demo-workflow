package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.ProxyApprovalUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalListDataDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.shared.UserOptionDto;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ProxyApprovalRepository;
import app.ninjin.springboottemplate.application.domain.CircularProxyException;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import app.ninjin.springboottemplate.application.domain.ProxyApprovalNotFoundException;
import app.ninjin.springboottemplate.application.domain.ProxyApprovalOverlapException;
import app.ninjin.springboottemplate.application.domain.SelfProxyException;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 代理承認設定に関するユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class ProxyApprovalService implements ProxyApprovalUseCase {

  private final ProxyApprovalRepository proxyApprovalRepository;
  private final ApplicantReferenceRepository applicantReferenceRepository;
  private final AuthenticatedUserHolder authenticatedUserHolder;

  @Override
  @Transactional(readOnly = true)
  public ProxyApprovalListDataDto loadListData(Long currentUserId) {
    List<ProxyApproval> proxyApprovals =
        proxyApprovalRepository.findByOriginalUserId(currentUserId);
    List<ApplicantReferenceRepository.UserReference> allUsers =
        applicantReferenceRepository.findAllEnabledUsers();

    Map<Long, String> userIdToName = new HashMap<>();
    for (ApplicantReferenceRepository.UserReference user : allUsers) {
      userIdToName.put(user.id(), user.name());
    }
    Map<Long, String> userNames = new HashMap<>();
    for (ProxyApproval pa : proxyApprovals) {
      String originalName = userIdToName.get(pa.originalUserId());
      if (originalName != null) {
        userNames.put(pa.originalUserId(), originalName);
      }
      String proxyName = userIdToName.get(pa.proxyUserId());
      if (proxyName != null) {
        userNames.put(pa.proxyUserId(), proxyName);
      }
    }

    List<ProxyApprovalDto> proxyApprovalDtos =
        proxyApprovals.stream().map(ApplicationDtoMappers::toDto).toList();
    List<UserOptionDto> userOptionDtos =
        allUsers.stream().map(ApplicationDtoMappers::toDto).toList();

    return new ProxyApprovalListDataDto(
        proxyApprovalDtos, userNames, currentUserId, userOptionDtos);
  }

  @Override
  public ProxyApprovalDto create(
      Long originalUserId, Long proxyUserId, LocalDate startDate, LocalDate endDate) {
    validateProxy(originalUserId, proxyUserId, startDate, endDate, null);

    Long id = proxyApprovalRepository.insert(originalUserId, proxyUserId, startDate, endDate);
    return ApplicationDtoMappers.toDto(
        proxyApprovalRepository
            .findById(id)
            .orElseThrow(() -> new ProxyApprovalNotFoundException(id)));
  }

  @Override
  public void update(Long id, Long proxyUserId, LocalDate startDate, LocalDate endDate) {
    ProxyApproval existing =
        proxyApprovalRepository
            .findById(id)
            .orElseThrow(() -> new ProxyApprovalNotFoundException(id));
    assertAuthorized(existing);

    validateProxy(existing.originalUserId(), proxyUserId, startDate, endDate, id);
    proxyApprovalRepository.update(id, proxyUserId, startDate, endDate);
  }

  @Override
  public void delete(Long id) {
    ProxyApproval existing =
        proxyApprovalRepository
            .findById(id)
            .orElseThrow(() -> new ProxyApprovalNotFoundException(id));
    assertAuthorized(existing);

    proxyApprovalRepository.delete(id);
  }

  @Override
  @Transactional(readOnly = true)
  public List<ProxyApprovalDto> findByOriginalUserId(Long originalUserId) {
    return proxyApprovalRepository.findByOriginalUserId(originalUserId).stream()
        .map(ApplicationDtoMappers::toDto)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public ProxyApprovalDto findById(Long id) {
    return ApplicationDtoMappers.toDto(
        proxyApprovalRepository
            .findById(id)
            .orElseThrow(() -> new ProxyApprovalNotFoundException(id)));
  }

  private void validateProxy(
      Long originalUserId,
      Long proxyUserId,
      LocalDate startDate,
      LocalDate endDate,
      @Nullable Long excludeId) {
    if (originalUserId.equals(proxyUserId)) {
      throw new SelfProxyException();
    }
    if (proxyApprovalRepository.existsOverlap(originalUserId, startDate, endDate, excludeId)) {
      throw new ProxyApprovalOverlapException();
    }
    if (proxyApprovalRepository.existsAsOriginalUser(proxyUserId)) {
      throw new CircularProxyException();
    }
  }

  private void assertAuthorized(ProxyApproval proxyApproval) {
    if (authenticatedUserHolder.isCurrentUserAdmin()) {
      return;
    }
    Long requesterId = authenticatedUserHolder.getCurrentUserId();
    if (!proxyApproval.originalUserId().equals(requesterId)) {
      throw new IllegalArgumentException("この代理承認設定を操作する権限がありません");
    }
  }
}
