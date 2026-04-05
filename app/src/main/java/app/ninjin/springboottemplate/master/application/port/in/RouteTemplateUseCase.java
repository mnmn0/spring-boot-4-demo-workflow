package app.ninjin.springboottemplate.master.application.port.in;

import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.ApprovalTypeDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.RouteTemplateDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.RouteTemplateIndexDataDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.RouteTemplateStepDto;
import app.ninjin.springboottemplate.master.application.port.in.dto.routetemplate.StepTypeDto;
import java.util.List;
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
  RouteTemplateIndexDataDto loadIndexData(Long applicationTypeId);

  /**
   * 指定された申請種別のルートテンプレートを取得する。
   *
   * @param applicationTypeId 申請種別 ID
   * @return ルートテンプレート（存在しない場合は空）
   */
  Optional<RouteTemplateDto> findByApplicationTypeId(Long applicationTypeId);

  /**
   * 指定されたルートテンプレートのステップ一覧を取得する。
   *
   * @param routeTemplateId ルートテンプレート ID
   * @return ステップのリスト（step_order 昇順）
   */
  List<RouteTemplateStepDto> findStepsByRouteTemplateId(Long routeTemplateId);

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
  RouteTemplateDto create(Long applicationTypeId);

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
  RouteTemplateStepDto addStep(
      Long applicationTypeId,
      StepTypeDto stepType,
      ApprovalTypeDto approvalType,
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
  RouteTemplateStepDto updateStep(
      Long applicationTypeId,
      Long stepId,
      StepTypeDto stepType,
      ApprovalTypeDto approvalType,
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

  /**
   * 申請種別 ID からルートテンプレートを特定してステップ並び替えを行う。
   *
   * @param applicationTypeId 申請種別 ID
   * @param orderedStepIds 並び替え後のステップ ID リスト（先頭が order=0）
   * @throws app.ninjin.springboottemplate.master.domain.RouteTemplateNotFoundException
   *     ルートテンプレートが見つからない場合
   */
  void reorderStepsByApplicationTypeId(Long applicationTypeId, List<Long> orderedStepIds);
}
