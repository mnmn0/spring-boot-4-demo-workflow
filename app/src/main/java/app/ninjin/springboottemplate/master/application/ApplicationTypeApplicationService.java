package app.ninjin.springboottemplate.master.application;

import app.ninjin.springboottemplate.master.application.port.in.ApplicationTypeUseCase;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 申請種別に関するユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
public class ApplicationTypeApplicationService implements ApplicationTypeUseCase {

  private final ApplicationTypeRepository applicationTypeRepository;

  ApplicationTypeApplicationService(ApplicationTypeRepository applicationTypeRepository) {
    this.applicationTypeRepository = applicationTypeRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public List<ApplicationType> findAll() {
    return applicationTypeRepository.findAll();
  }

  @Override
  @Transactional(readOnly = true)
  public List<ApplicationType> findAllEnabled() {
    return applicationTypeRepository.findAllEnabled();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<ApplicationType> findById(Long id) {
    return applicationTypeRepository.findById(id);
  }

  @Override
  public ApplicationType create(String name, @Nullable String description) {
    Long id = applicationTypeRepository.insert(name, description);
    return applicationTypeRepository
        .findById(id)
        .orElseThrow(() -> new ApplicationTypeNotFoundException(id));
  }

  @Override
  public ApplicationType update(Long id, String name, @Nullable String description) {
    applicationTypeRepository
        .findById(id)
        .orElseThrow(() -> new ApplicationTypeNotFoundException(id));
    applicationTypeRepository.update(id, name, description);
    return applicationTypeRepository
        .findById(id)
        .orElseThrow(() -> new ApplicationTypeNotFoundException(id));
  }

  @Override
  public ApplicationType toggleEnabled(Long id) {
    ApplicationType current =
        applicationTypeRepository
            .findById(id)
            .orElseThrow(() -> new ApplicationTypeNotFoundException(id));
    applicationTypeRepository.updateEnabled(id, !current.enabled());
    return applicationTypeRepository
        .findById(id)
        .orElseThrow(() -> new ApplicationTypeNotFoundException(id));
  }
}
