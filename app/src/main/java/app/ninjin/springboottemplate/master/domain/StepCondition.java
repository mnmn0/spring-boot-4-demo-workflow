package app.ninjin.springboottemplate.master.domain;

/** 承認ステップの条件分岐を表すドメインレコード。 */
public record StepCondition(String fieldName, String operator, String value) {}
