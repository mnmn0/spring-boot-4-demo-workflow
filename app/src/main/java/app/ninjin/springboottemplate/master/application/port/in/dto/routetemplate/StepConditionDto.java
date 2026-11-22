package app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate;

/**
 * 承認ステップの条件分岐を表す公開 API 用 DTO。
 *
 * @param fieldName 対象フィールド名
 * @param operator 比較演算子
 * @param value 比較値
 */
public record StepConditionDto(String fieldName, String operator, String value) {}
