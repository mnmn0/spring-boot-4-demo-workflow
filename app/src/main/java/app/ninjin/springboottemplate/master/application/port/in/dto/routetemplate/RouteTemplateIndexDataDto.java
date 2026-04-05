package app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate;

import app.ninjin.springboottemplate.master.application.port.in.dto.applicationtype.ApplicationTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.formfield.FormFieldDefinitionDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.shared.PositionOptionDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.shared.UserOptionDto;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * ルートテンプレート管理画面の一覧表示データ（公開 API 用 DTO）。
 *
 * @param applicationType 申請種別
 * @param routeTemplate ルートテンプレート（存在しない場合は null）
 * @param steps ステップのリスト
 * @param conditionFields 条件分岐に使用するフォームフィールド定義のリスト
 * @param conditionJsonMap ステップ ID → 条件 JSON 文字列のマップ
 * @param userNameMap ユーザー ID → ユーザー名のマップ
 * @param positionNameMap 役職 ID → 役職名のマップ
 * @param users ユーザー選択肢のリスト
 * @param positions 役職選択肢のリスト
 */
public record RouteTemplateIndexDataDto(
    ApplicationTypeDto applicationType,
    @Nullable RouteTemplateDto routeTemplate,
    List<RouteTemplateStepDto> steps,
    List<FormFieldDefinitionDto> conditionFields,
    Map<Long, String> conditionJsonMap,
    Map<Long, String> userNameMap,
    Map<Long, String> positionNameMap,
    List<UserOptionDto> users,
    List<PositionOptionDto> positions) {

  public RouteTemplateIndexDataDto {
    steps = List.copyOf(steps);
    conditionFields = List.copyOf(conditionFields);
    conditionJsonMap = Map.copyOf(conditionJsonMap);
    userNameMap = Map.copyOf(userNameMap);
    positionNameMap = Map.copyOf(positionNameMap);
    users = List.copyOf(users);
    positions = List.copyOf(positions);
  }
}
