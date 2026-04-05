package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.ApplicationRepository;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationFormValue;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;

/** {@link ApplicationRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisApplicationRepository implements ApplicationRepository {

  private final ApplicationMapper mapper;

  @Override
  public Long insert(Long applicationTypeId, Long applicantId, String title) {
    return mapper.insert(applicationTypeId, applicantId, title);
  }

  @Override
  public int updateTitleAndStatus(Long id, String title, ApplicationStatus status) {
    return mapper.updateTitleAndStatus(id, title, status.name());
  }

  @Override
  public int updateStatus(Long id, ApplicationStatus status) {
    return mapper.updateStatus(id, status.name());
  }

  @Override
  public Optional<Application> findById(Long id) {
    return Optional.ofNullable(mapper.findById(id)).map(this::toApplication);
  }

  @Override
  public List<ApplicationSummaryRow> findByApplicantId(
      Long applicantId, Set<ApplicationStatus> statuses, int offset, int limit) {
    Set<String> statusStrings =
        statuses.stream().map(ApplicationStatus::name).collect(Collectors.toSet());
    return mapper.findByApplicantId(applicantId, statusStrings, offset, limit).stream()
        .map(
            r ->
                new ApplicationSummaryRow(
                    r.id(), r.title(), r.applicationTypeName(), r.status(), r.createdAt()))
        .toList();
  }

  @Override
  public long countByApplicantId(Long applicantId, Set<ApplicationStatus> statuses) {
    Set<String> statusStrings =
        statuses.stream().map(ApplicationStatus::name).collect(Collectors.toSet());
    return mapper.countByApplicantId(applicantId, statusStrings);
  }

  @Override
  public List<ApplicationSummaryRow> findByApplicantIdFiltered(
      Long applicantId,
      Set<ApplicationStatus> statuses,
      @Nullable Long applicationTypeId,
      @Nullable LocalDate dateFrom,
      @Nullable LocalDate dateTo,
      int offset,
      int limit) {
    Set<String> statusStrings =
        statuses.stream().map(ApplicationStatus::name).collect(Collectors.toSet());
    return mapper
        .findByApplicantIdFiltered(
            applicantId, statusStrings, applicationTypeId, dateFrom, dateTo, offset, limit)
        .stream()
        .map(
            r ->
                new ApplicationSummaryRow(
                    r.id(), r.title(), r.applicationTypeName(), r.status(), r.createdAt()))
        .toList();
  }

  @Override
  public long countByApplicantIdFiltered(
      Long applicantId,
      Set<ApplicationStatus> statuses,
      @Nullable Long applicationTypeId,
      @Nullable LocalDate dateFrom,
      @Nullable LocalDate dateTo) {
    Set<String> statusStrings =
        statuses.stream().map(ApplicationStatus::name).collect(Collectors.toSet());
    return mapper.countByApplicantIdFiltered(
        applicantId, statusStrings, applicationTypeId, dateFrom, dateTo);
  }

  @Override
  public Map<String, Long> countByApplicantIdGroupedByStatus(Long applicantId) {
    Map<String, Long> result = new HashMap<>();
    for (StatusCountRow row : mapper.countGroupByStatus(applicantId)) {
      result.put(row.status(), row.count());
    }
    return result;
  }

  @Override
  public List<ApplicationSummaryRow> findRecentByApplicantId(Long applicantId, int limit) {
    return mapper.findRecentByApplicantId(applicantId, limit).stream()
        .map(
            r ->
                new ApplicationSummaryRow(
                    r.id(), r.title(), r.applicationTypeName(), r.status(), r.createdAt()))
        .toList();
  }

  @Override
  public void upsertFormValue(
      Long applicationId, Long formFieldDefinitionId, @Nullable String value) {
    mapper.upsertFormValue(applicationId, formFieldDefinitionId, value);
  }

  @Override
  public List<ApplicationFormValue> findFormValuesByApplicationId(Long applicationId) {
    return mapper.findFormValuesByApplicationId(applicationId).stream()
        .map(this::toFormValue)
        .toList();
  }

  private Application toApplication(ApplicationRow row) {
    return new Application(
        row.id(),
        row.applicationTypeId(),
        row.applicantId(),
        row.title(),
        ApplicationStatus.valueOf(row.status()),
        row.createdAt(),
        row.updatedAt());
  }

  private ApplicationFormValue toFormValue(ApplicationFormValueRow row) {
    return new ApplicationFormValue(
        row.id(), row.applicationId(), row.formFieldDefinitionId(), row.value(), row.createdAt());
  }
}
