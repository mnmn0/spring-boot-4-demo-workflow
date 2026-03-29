package app.ninjin.springboottemplate.master.domain;

/** 承認ステップの種別を表す列挙型。 */
public enum StepType {
  SPECIFIC_USER,
  APPLICANT_MANAGER,
  DEPARTMENT_MANAGER,
  UPPER_DEPARTMENT_MANAGER,
  SPECIFIC_ROLE
}
