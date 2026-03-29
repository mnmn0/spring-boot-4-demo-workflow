package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.ProxyApprovalRepository;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;

/** {@link ProxyApprovalRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisProxyApprovalRepository implements ProxyApprovalRepository {

  private final ProxyApprovalMapper mapper;

  @Override
  public Long insert(
      Long originalUserId, Long proxyUserId, LocalDate startDate, LocalDate endDate) {
    return mapper.insert(originalUserId, proxyUserId, startDate, endDate);
  }

  @Override
  public int update(Long id, Long proxyUserId, LocalDate startDate, LocalDate endDate) {
    return mapper.update(id, proxyUserId, startDate, endDate);
  }

  @Override
  public int delete(Long id) {
    return mapper.delete(id);
  }

  @Override
  public Optional<ProxyApproval> findById(Long id) {
    return Optional.ofNullable(mapper.findById(id)).map(this::toProxyApproval);
  }

  @Override
  public List<ProxyApproval> findByOriginalUserId(Long originalUserId) {
    return mapper.findByOriginalUserId(originalUserId).stream().map(this::toProxyApproval).toList();
  }

  @Override
  public List<ProxyApproval> findActiveByProxyUserId(Long proxyUserId, LocalDate date) {
    return mapper.findActiveByProxyUserId(proxyUserId, date).stream()
        .map(this::toProxyApproval)
        .toList();
  }

  @Override
  public boolean existsOverlap(
      Long originalUserId, LocalDate startDate, LocalDate endDate, @Nullable Long excludeId) {
    return mapper.existsOverlap(originalUserId, startDate, endDate, excludeId);
  }

  @Override
  public boolean existsAsOriginalUser(Long proxyUserId) {
    return mapper.existsAsOriginalUser(proxyUserId);
  }

  private ProxyApproval toProxyApproval(ProxyApprovalRow row) {
    return new ProxyApproval(
        row.id(),
        row.originalUserId(),
        row.proxyUserId(),
        row.startDate(),
        row.endDate(),
        row.createdAt(),
        row.updatedAt());
  }
}
