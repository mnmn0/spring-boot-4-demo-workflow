package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.ProxyApprovalCommandUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalDto;
import app.ninjin.springboottemplate.application.application.port.out.ProxyApprovalRepository;
import app.ninjin.springboottemplate.application.domain.CircularProxyException;
import app.ninjin.springboottemplate.application.domain.NotProxyApprovalOwnerException;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import app.ninjin.springboottemplate.application.domain.ProxyApprovalNotFoundException;
import app.ninjin.springboottemplate.application.domain.ProxyApprovalOverlapException;
import app.ninjin.springboottemplate.application.domain.SelfProxyException;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 代理承認設定の更新系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class ProxyApprovalCommandService implements ProxyApprovalCommandUseCase {

  private final ProxyApprovalRepository proxyApprovalRepository;
  private final AuthenticatedUserHolder authenticatedUserHolder;

  @Override
  public ProxyApprovalDto create(
      Long originalUserId, Long proxyUserId, LocalDate startDate, LocalDate endDate) {
    assertAuthorizedForOriginalUser(originalUserId);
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
      throw new NotProxyApprovalOwnerException(proxyApproval.id(), requesterId);
    }
  }

  private void assertAuthorizedForOriginalUser(Long originalUserId) {
    if (authenticatedUserHolder.isCurrentUserAdmin()) {
      return;
    }
    Long requesterId = authenticatedUserHolder.getCurrentUserId();
    if (!originalUserId.equals(requesterId)) {
      throw new NotProxyApprovalOwnerException(null, requesterId);
    }
  }
}
