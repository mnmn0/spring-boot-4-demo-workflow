package app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate;

/** 承認ステップの種別を表す列挙型（公開 API 用）。ドメイン層の {@code StepType} に対応する。 */
public enum StepTypeDto {
  SPECIFIC_USER,
  APPLICANT_MANAGER,
  DEPARTMENT_MANAGER,
  UPPER_DEPARTMENT_MANAGER,
  SPECIFIC_ROLE
}
