package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.ProxyApprovalQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalListDataDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.shared.UserOptionDto;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ProxyApprovalRepository;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import app.ninjin.springboottemplate.application.domain.ProxyApprovalNotFoundException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 代理承認設定の参照系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProxyApprovalQueryService implements ProxyApprovalQueryUseCase {

  private final ProxyApprovalRepository proxyApprovalRepository;
  private final ApplicantReferenceRepository applicantReferenceRepository;

  @Override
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
  public List<ProxyApprovalDto> findByOriginalUserId(Long originalUserId) {
    return proxyApprovalRepository.findByOriginalUserId(originalUserId).stream()
        .map(ApplicationDtoMappers::toDto)
        .toList();
  }

  @Override
  public ProxyApprovalDto findById(Long id) {
    return ApplicationDtoMappers.toDto(
        proxyApprovalRepository
            .findById(id)
            .orElseThrow(() -> new ProxyApprovalNotFoundException(id)));
  }
}
