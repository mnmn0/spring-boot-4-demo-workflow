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

/** ルートテンプレートに関するユースケースを定義するインターフェース。 */
public interface RouteTemplateUseCase {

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
      List<PositionReferenceRepository.PositionReference> positions) {}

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
   * ルートテンプレートを新規作成する（ステップなし）。
   *
   * @param applicationTypeId 申請種別 ID
   * @return 作成されたルートテンプレート
   * @throws app.ninjin.springboottemplate.master.domain.ApplicationTypeNotFoundException
   *     申請種別が見つからない場合
   * @throws app.ninjin.springboottemplate.master.domain.RouteTemplateAlreadyExistsException
   *     既にルートテンプレートが存在する場合
   */
  RouteTemplate create(Long applicationTypeId);

  /**
   * ルートテンプレートにステップを追加する。
   *
   * @param applicationTypeId 申請種別 ID
   * @param stepType ステップ種別
   * @param approvalType 承認タイプ
   * @param assigneeUserId 特定ユーザー ID（SPECIFIC_USER の場合のみ）
   * @param assigneePositionId 特定役職 ID（SPECIFIC_ROLE の場合のみ）
   * @param conditionJson 条件分岐 JSON 文字列（null 可）
   * @return 作成されたステップ
   * @throws app.ninjin.springboottemplate.master.domain.RouteTemplateNotFoundException
   *     ルートテンプレートが見つからない場合
   * @throws app.ninjin.springboottemplate.master.domain.RouteTemplateStepLimitExceededException
   *     ステップ数が上限を超えた場合
   * @throws app.ninjin.springboottemplate.master.domain.InvalidConditionFieldException
   *     条件分岐のフィールドが無効な場合
   */
  RouteTemplateStep addStep(
      Long applicationTypeId,
      StepType stepType,
      ApprovalType approvalType,
      @Nullable Long assigneeUserId,
      @Nullable Long assigneePositionId,
      @Nullable String conditionJson);

  /**
   * ルートテンプレートステップを更新する。
   *
   * @param applicationTypeId 申請種別 ID（条件分岐バリデーション用）
   * @param stepId ステップ ID
   * @param stepType ステップ種別
   * @param approvalType 承認タイプ
   * @param assigneeUserId 特定ユーザー ID（SPECIFIC_USER の場合のみ）
   * @param assigneePositionId 特定役職 ID（SPECIFIC_ROLE の場合のみ）
   * @param conditionJson 条件分岐 JSON 文字列（null 可）
   * @return 更新されたステップ
   * @throws app.ninjin.springboottemplate.master.domain.RouteTemplateStepNotFoundException
   *     ステップが見つからない場合
   * @throws app.ninjin.springboottemplate.master.domain.InvalidConditionFieldException
   *     条件分岐のフィールドが無効な場合
   */
  RouteTemplateStep updateStep(
      Long applicationTypeId,
      Long stepId,
      StepType stepType,
      ApprovalType approvalType,
      @Nullable Long assigneeUserId,
      @Nullable Long assigneePositionId,
      @Nullable String conditionJson);

  /**
   * ルートテンプレートステップを削除する。
   *
   * @param stepId ステップ ID
   * @throws app.ninjin.springboottemplate.master.domain.RouteTemplateStepNotFoundException
   *     ステップが見つからない場合
   */
  void deleteStep(Long stepId);

  /**
   * ルートテンプレートステップの並び順を更新する。
   *
   * @param routeTemplateId ルートテンプレート ID
   * @param orderedStepIds 並び替え後のステップ ID リスト（先頭が order=0）
   */
  void reorderSteps(Long routeTemplateId, List<Long> orderedStepIds);
}
