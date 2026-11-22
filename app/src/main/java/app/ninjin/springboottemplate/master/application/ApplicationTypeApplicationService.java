package app.ninjin.springboottemplate.master.application;

import app.ninjin.springboottemplate.master.application.port.in.ApplicationTypeUseCase;
import app.ninjin.springboottemplate.master.application.port.in.dto.applicationtype.ApplicationTypeDto;
import app.ninjin.springboottemplate.master.application.port.out.ApplicationTypeRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNameAlreadyExistsException;
import app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 申請種別に関するユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class ApplicationTypeApplicationService implements ApplicationTypeUseCase {

  private final ApplicationTypeRepository applicationTypeRepository;

  @Override
  @Transactional(readOnly = true)
  public List<ApplicationTypeDto> findAll() {
    return MasterDtoMapper.toApplicationTypeDtoList(applicationTypeRepository.findAll());
  }

  @Override
  @Transactional(readOnly = true)
  public List<ApplicationTypeDto> findAllEnabled() {
    return MasterDtoMapper.toApplicationTypeDtoList(applicationTypeRepository.findAllEnabled());
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<ApplicationTypeDto> findById(Long id) {
    return applicationTypeRepository.findById(id).map(MasterDtoMapper::toDto);
  }

  @Override
  public ApplicationTypeDto create(String name, @Nullable String description) {
    if (applicationTypeRepository.existsByName(name)) {
      throw new ApplicationTypeNameAlreadyExistsException(name);
    }
    try {
      Long id = applicationTypeRepository.insert(name, description);
      ApplicationType created =
          applicationTypeRepository
              .findById(id)
              .orElseThrow(() -> new ApplicationTypeNotFoundException(id));
      return MasterDtoMapper.toDto(created);
    } catch (DuplicateKeyException e) {
      throw new ApplicationTypeNameAlreadyExistsException(name);
    }
  }

  @Override
  public ApplicationTypeDto update(Long id, String name, @Nullable String description) {
    if (applicationTypeRepository.existsByNameExcludingId(name, id)) {
      throw new ApplicationTypeNameAlreadyExistsException(name);
    }
    try {
      int affected = applicationTypeRepository.update(id, name, description);
      if (affected == 0) {
        throw new ApplicationTypeNotFoundException(id);
      }
      ApplicationType updated =
          applicationTypeRepository
              .findById(id)
              .orElseThrow(() -> new ApplicationTypeNotFoundException(id));
      return MasterDtoMapper.toDto(updated);
    } catch (DuplicateKeyException e) {
      throw new ApplicationTypeNameAlreadyExistsException(name);
    }
  }

  @Override
  public ApplicationTypeDto toggleEnabled(Long id) {
    ApplicationType current =
        applicationTypeRepository
            .findById(id)
            .orElseThrow(() -> new ApplicationTypeNotFoundException(id));
    int affected = applicationTypeRepository.updateEnabled(id, !current.enabled());
    if (affected == 0) {
      throw new ApplicationTypeNotFoundException(id);
    }
    ApplicationType updated =
        applicationTypeRepository
            .findById(id)
            .orElseThrow(() -> new ApplicationTypeNotFoundException(id));
    return MasterDtoMapper.toDto(updated);
  }
}
