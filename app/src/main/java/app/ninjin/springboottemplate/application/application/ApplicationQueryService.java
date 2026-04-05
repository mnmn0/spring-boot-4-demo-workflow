package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.ApplicationQueryUseCase;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationDetailDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationPageDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationSummaryDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalActionDisplayDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalRouteDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalStepDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.forms.EditFormDataDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.forms.FormFieldInfoDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.forms.FormValueDisplayDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.forms.NewFormDataDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.shared.ApplicationTypeInfoSummaryDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.shared.ApplicationTypeReferenceDto;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository.ApplicationTypeReference;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalActionRepository;
import app.ninjin.springboottemplate.application.application.port.out.ApprovalRouteRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationFormValue;
import app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 申請の参照系ユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ApplicationQueryService implements ApplicationQueryUseCase {

  private static final int PAGE_SIZE = 20;

  private final ApplicationRepository applicationRepository;
  private final ApprovalRouteRepository approvalRouteRepository;
  private final ApprovalActionRepository approvalActionRepository;
  private final ApplicationTypeReferenceRepository applicationTypeReferenceRepository;
  private final FormFieldReferenceRepository formFieldReferenceRepository;
  private final ApplicantReferenceRepository applicantReferenceRepository;

  @Override
  public ApplicationDetailDto findDetailById(Long applicationId) {
    Application app =
        applicationRepository
            .findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException(applicationId));

    String applicationTypeName =
        applicationTypeReferenceRepository
            .findById(app.applicationTypeId())
            .map(ApplicationTypeReference::name)
            .orElse("不明");

    String applicantName =
        applicantReferenceRepository.findUserNameById(app.applicantId()).orElse("不明");

    List<FormValueDisplayDto> formValues =
        buildFormValueDisplays(applicationId, app.applicationTypeId());

    @Nullable ApprovalRoute approvalRoute =
        approvalRouteRepository.findRouteByApplicationId(applicationId).orElse(null);

    List<ApprovalStep> approvalSteps =
        approvalRoute != null
            ? approvalRouteRepository.findStepsByRouteId(approvalRoute.id())
            : List.of();

    Map<Long, String> stepAssigneeNames = new HashMap<>();
    for (ApprovalStep step : approvalSteps) {
      applicantReferenceRepository
          .findUserNameById(step.assigneeId())
          .ifPresent(name -> stepAssigneeNames.put(step.id(), name));
    }

    List<ApprovalActionDisplayDto> approvalActions =
        approvalActionRepository.findByApplicationId(applicationId).stream()
            .map(
                s ->
                    new ApprovalActionDisplayDto(
                        s.stepOrder(),
                        s.actorName(),
                        ApplicationDtoMappers.toDto(s.actionType()),
                        s.comment(),
                        s.actedAt()))
            .toList();

    @Nullable ApprovalRouteDto approvalRouteDto =
        approvalRoute != null ? ApplicationDtoMappers.toDto(approvalRoute) : null;
    List<ApprovalStepDto> approvalStepDtos =
        approvalSteps.stream().map(ApplicationDtoMappers::toDto).toList();

    return new ApplicationDetailDto(
        ApplicationDtoMappers.toDto(app),
        applicationTypeName,
        applicantName,
        formValues,
        approvalRouteDto,
        approvalStepDtos,
        stepAssigneeNames,
        approvalActions);
  }

  @Override
  public ApplicationPageDto listByApplicant(
      Long applicantId,
      Set<ApplicationStatusDto> statuses,
      @Nullable Long applicationTypeId,
      @Nullable LocalDate dateFrom,
      @Nullable LocalDate dateTo,
      int page) {
    int safePage = Math.max(1, page);
    int offset = (safePage - 1) * PAGE_SIZE;

    Set<ApplicationStatus> domainStatuses =
        statuses.stream().map(ApplicationDtoMappers::toDomain).collect(Collectors.toSet());

    List<ApplicationRepository.ApplicationSummaryRow> rows =
        applicationRepository.findByApplicantIdFiltered(
            applicantId, domainStatuses, applicationTypeId, dateFrom, dateTo, offset, PAGE_SIZE);
    long totalCount =
        applicationRepository.countByApplicantIdFiltered(
            applicantId, domainStatuses, applicationTypeId, dateFrom, dateTo);
    int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);

    List<ApplicationSummaryDto> items =
        rows.stream()
            .map(
                r ->
                    new ApplicationSummaryDto(
                        r.id(),
                        r.title(),
                        r.applicationTypeName(),
                        ApplicationDtoMappers.toDto(ApplicationStatus.valueOf(r.status())),
                        r.createdAt()))
            .toList();

    return new ApplicationPageDto(items, totalCount, safePage, Math.max(1, totalPages));
  }

  @Override
  public List<ApplicationTypeInfoSummaryDto> listApplicationTypes() {
    return applicationTypeReferenceRepository.findAllEnabled().stream()
        .map(t -> new ApplicationTypeInfoSummaryDto(t.id(), t.name()))
        .toList();
  }

  @Override
  public Map<ApplicationStatusDto, Long> countByApplicantGroupedByStatus(Long applicantId) {
    Map<String, Long> raw = applicationRepository.countByApplicantIdGroupedByStatus(applicantId);
    Map<ApplicationStatusDto, Long> result = new EnumMap<>(ApplicationStatusDto.class);
    for (ApplicationStatus status : ApplicationStatus.values()) {
      result.put(ApplicationDtoMappers.toDto(status), raw.getOrDefault(status.name(), 0L));
    }
    return result;
  }

  @Override
  public List<ApplicationSummaryDto> listRecentByApplicant(Long applicantId, int limit) {
    return applicationRepository.findRecentByApplicantId(applicantId, limit).stream()
        .map(
            r ->
                new ApplicationSummaryDto(
                    r.id(),
                    r.title(),
                    r.applicationTypeName(),
                    ApplicationDtoMappers.toDto(ApplicationStatus.valueOf(r.status())),
                    r.createdAt()))
        .toList();
  }

  @Override
  public NewFormDataDto getNewFormData(@Nullable Long applicationTypeId) {
    List<ApplicationTypeReference> types = applicationTypeReferenceRepository.findAllEnabled();

    if (types.isEmpty()) {
      return new NewFormDataDto(List.of(), List.of(), null);
    }

    Long selectedTypeId = applicationTypeId != null ? applicationTypeId : types.getFirst().id();
    List<FormFieldReference> fields =
        formFieldReferenceRepository.findByApplicationTypeId(selectedTypeId);

    List<ApplicationTypeReferenceDto> typeDtos =
        types.stream().map(ApplicationDtoMappers::toDto).toList();
    List<FormFieldInfoDto> fieldDtos = fields.stream().map(ApplicationDtoMappers::toDto).toList();

    return new NewFormDataDto(typeDtos, fieldDtos, selectedTypeId);
  }

  @Override
  public EditFormDataDto getEditFormData(Long applicationId, Long applicantId) {
    Application app =
        applicationRepository
            .findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException(applicationId));

    if (!app.applicantId().equals(applicantId)) {
      throw new IllegalArgumentException("この申請を操作する権限がありません");
    }

    String applicationTypeName =
        applicationTypeReferenceRepository
            .findById(app.applicationTypeId())
            .map(ApplicationTypeReference::name)
            .orElse("不明");

    List<FormFieldReference> fields =
        formFieldReferenceRepository.findByApplicationTypeId(app.applicationTypeId());

    List<ApplicationFormValue> storedValues =
        applicationRepository.findFormValuesByApplicationId(applicationId);
    Map<Long, String> formValueMap = new HashMap<>();
    for (ApplicationFormValue fv : storedValues) {
      if (fv.value() != null) {
        formValueMap.put(fv.formFieldDefinitionId(), fv.value());
      }
    }

    ApplicationDto appDto = ApplicationDtoMappers.toDto(app);
    List<FormFieldInfoDto> fieldDtos = fields.stream().map(ApplicationDtoMappers::toDto).toList();

    return new EditFormDataDto(appDto, applicationTypeName, fieldDtos, formValueMap);
  }

  private List<FormValueDisplayDto> buildFormValueDisplays(
      Long applicationId, Long applicationTypeId) {
    List<ApplicationFormValue> formValues =
        applicationRepository.findFormValuesByApplicationId(applicationId);
    List<FormFieldReference> fields =
        formFieldReferenceRepository.findByApplicationTypeId(applicationTypeId);

    Map<Long, ApplicationFormValue> valueMap =
        formValues.stream()
            .collect(Collectors.toMap(ApplicationFormValue::formFieldDefinitionId, v -> v));

    return fields.stream()
        .map(
            field -> {
              ApplicationFormValue fv = valueMap.get(field.id());
              String value = fv != null ? fv.value() : null;
              return new FormValueDisplayDto(field.id(), field.fieldName(), field.label(), value);
            })
        .toList();
  }
}
