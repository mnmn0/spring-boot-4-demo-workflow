package app.ninjin.springboottemplate.master.application;

import app.ninjin.springboottemplate.master.application.port.in.ApplicationTypeQueryUseCase;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 申請種別の参照系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ApplicationTypeQueryService implements ApplicationTypeQueryUseCase {

  private final ApplicationTypeRepository applicationTypeRepository;

  @Override
  public List<ApplicationType> findAll() {
    return applicationTypeRepository.findAll();
  }

  @Override
  public List<ApplicationType> findAllEnabled() {
    return applicationTypeRepository.findAllEnabled();
  }

  @Override
  public Optional<ApplicationType> findById(Long id) {
    return applicationTypeRepository.findById(id);
  }
}
