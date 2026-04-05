package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalActionTypeDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalRouteDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalStepDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalStepStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.approvals.ApprovalStepTypeDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.forms.FormFieldInfoDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.shared.ApplicationTypeReferenceDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.shared.UserOptionDto;
import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository.UserReference;
import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository.ApplicationTypeReference;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalActionType;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalStepType;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;

/** application モジュール内の domain 型と port/in/dto 型を相互変換するヘルパー。 */
final class ApplicationDtoMappers {

  private ApplicationDtoMappers() {}

  static ApplicationDto toDto(Application app) {
    return new ApplicationDto(
        app.id(),
        app.applicationTypeId(),
        app.applicantId(),
        app.title(),
        toDto(app.status()),
        app.createdAt(),
        app.updatedAt());
  }

  static ApplicationStatusDto toDto(ApplicationStatus status) {
    return ApplicationStatusDto.valueOf(status.name());
  }

  static ApplicationStatus toDomain(ApplicationStatusDto status) {
    return ApplicationStatus.valueOf(status.name());
  }

  static ApprovalStepStatusDto toDto(ApprovalStepStatus status) {
    return ApprovalStepStatusDto.valueOf(status.name());
  }

  static ApprovalStepTypeDto toDto(ApprovalStepType type) {
    return ApprovalStepTypeDto.valueOf(type.name());
  }

  static ApprovalActionTypeDto toDto(ApprovalActionType type) {
    return ApprovalActionTypeDto.valueOf(type.name());
  }

  static ApprovalRouteDto toDto(ApprovalRoute route) {
    return new ApprovalRouteDto(route.id(), route.applicationId(), route.createdAt());
  }

  static ApprovalStepDto toDto(ApprovalStep step) {
    return new ApprovalStepDto(
        step.id(),
        step.approvalRouteId(),
        step.stepOrder(),
        step.assigneeId(),
        toDto(step.approvalType()),
        toDto(step.status()),
        step.createdAt(),
        step.updatedAt());
  }

  static ProxyApprovalDto toDto(ProxyApproval proxy) {
    return new ProxyApprovalDto(
        proxy.id(),
        proxy.originalUserId(),
        proxy.proxyUserId(),
        proxy.startDate(),
        proxy.endDate(),
        proxy.createdAt(),
        proxy.updatedAt());
  }

  static ApplicationTypeReferenceDto toDto(ApplicationTypeReference ref) {
    return new ApplicationTypeReferenceDto(ref.id(), ref.name(), ref.description(), ref.enabled());
  }

  static FormFieldInfoDto toDto(FormFieldReference ref) {
    return new FormFieldInfoDto(
        ref.id(),
        ref.fieldName(),
        ref.label(),
        ref.fieldType(),
        ref.required(),
        ref.options(),
        ref.usedForCondition());
  }

  static UserOptionDto toDto(UserReference ref) {
    return new UserOptionDto(ref.id(), ref.name(), ref.departmentId(), ref.positionId());
  }
}
