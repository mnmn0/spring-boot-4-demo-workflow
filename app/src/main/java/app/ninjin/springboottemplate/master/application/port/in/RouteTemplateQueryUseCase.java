package app.ninjin.springboottemplate.master.application.port.in;

import app.ninjin.springboottemplate.master.application.port.out.PositionReferenceRepository;
import app.ninjin.springboottemplate.master.application.port.out.UserReferenceRepository;
import app.ninjin.springboottemplate.master.domain.ApplicationType;
import app.ninjin.springboottemplate.master.domain.ApprovalType;
import app.ninjin.springboottemplate.master.domain.FormFieldDefinition;
import app.ninjin.springboottemplate.master.domain.RouteTemplate;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStep;
import app.ninjin.springboottemplate.master.domain.StepType;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** ルートテンプレートの参照系ユースケースを定義するインターフェース。 */
public interface RouteTemplateQueryUseCase {

  /**
   * ルートテンプレート管理画面の一覧表示に必要なデータを取得する。
   *
   * @param applicationTypeId 申請種別 ID
   * @return 一覧表示データ
   * @throws app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException
   *     申請種別が見つからない場合
   */
  RouteTemplateIndexData loadIndexData(Long applicationTypeId);

  /**
   * 指定された申請種別のルートテンプレートを取得する。
   *
   * @param applicationTypeId 申請種別 ID
   * @return ルートテンプレート（存在しない場合は空）
   */
  Optional<RouteTemplate> findByApplicationTypeId(Long applicationTypeId);

  /**
   * 指定されたルートテンプレートのステップ一覧を取得する。
   *
   * @param routeTemplateId ルートテンプレート ID
   * @return ステップのリスト（step_order 昇順）
   */
  List<RouteTemplateStep> findStepsByRouteTemplateId(Long routeTemplateId);

  /**
   * ルートテンプレート管理画面の一覧表示データ。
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
   * @param stepTypes 選択可能なステップ種別
   * @param approvalTypes 選択可能な承認タイプ
   */
  record RouteTemplateIndexData(
      ApplicationType applicationType,
      @Nullable RouteTemplate routeTemplate,
      List<RouteTemplateStep> steps,
      List<FormFieldDefinition> conditionFields,
      Map<Long, String> conditionJsonMap,
      Map<Long, String> userNameMap,
      Map<Long, String> positionNameMap,
      List<UserReferenceRepository.UserReference> users,
      List<PositionReferenceRepository.PositionReference> positions,
      List<StepType> stepTypes,
      List<ApprovalType> approvalTypes) {}
}
