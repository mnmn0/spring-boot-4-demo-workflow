package app.ninjin.springboottemplate.application.application;

import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationTypeInfoDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApprovalActionTypeDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApprovalRouteDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApprovalStepDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApprovalStepStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApprovalStepTypeDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.FormFieldInfoDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ProxyApprovalDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.UserOptionDto;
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
    return switch (status) {
      case DRAFT -> ApplicationStatusDto.DRAFT;
      case IN_PROGRESS -> ApplicationStatusDto.IN_PROGRESS;
      case APPROVED -> ApplicationStatusDto.APPROVED;
      case REJECTED -> ApplicationStatusDto.REJECTED;
      case SENT_BACK -> ApplicationStatusDto.SENT_BACK;
    };
  }

  static ApplicationStatus toDomain(ApplicationStatusDto status) {
    return switch (status) {
      case DRAFT -> ApplicationStatus.DRAFT;
      case IN_PROGRESS -> ApplicationStatus.IN_PROGRESS;
      case APPROVED -> ApplicationStatus.APPROVED;
      case REJECTED -> ApplicationStatus.REJECTED;
      case SENT_BACK -> ApplicationStatus.SENT_BACK;
    };
  }

  static ApprovalStepStatusDto toDto(ApprovalStepStatus status) {
    return switch (status) {
      case WAITING -> ApprovalStepStatusDto.WAITING;
      case CURRENT -> ApprovalStepStatusDto.CURRENT;
      case APPROVED -> ApprovalStepStatusDto.APPROVED;
      case SENT_BACK -> ApprovalStepStatusDto.SENT_BACK;
      case REJECTED -> ApprovalStepStatusDto.REJECTED;
      case SKIPPED -> ApprovalStepStatusDto.SKIPPED;
    };
  }

  static ApprovalStepTypeDto toDto(ApprovalStepType type) {
    return switch (type) {
      case APPROVE -> ApprovalStepTypeDto.APPROVE;
      case CIRCULATION -> ApprovalStepTypeDto.CIRCULATION;
    };
  }

  static ApprovalActionTypeDto toDto(ApprovalActionType type) {
    return switch (type) {
      case APPROVE -> ApprovalActionTypeDto.APPROVE;
      case REJECT -> ApprovalActionTypeDto.REJECT;
      case SEND_BACK -> ApprovalActionTypeDto.SEND_BACK;
      case CIRCULATE -> ApprovalActionTypeDto.CIRCULATE;
    };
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

  static ApplicationTypeInfoDto toDto(ApplicationTypeReference ref) {
    return new ApplicationTypeInfoDto(ref.id(), ref.name(), ref.description(), ref.enabled());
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
