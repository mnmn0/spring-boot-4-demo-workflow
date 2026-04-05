package app.ninjin.springboottemplate.master.application.port.in;

import app.ninjin.springboottemplate.master.domain.ApprovalType;
import app.ninjin.springboottemplate.master.domain.RouteTemplate;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStep;
import app.ninjin.springboottemplate.master.domain.StepType;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** ルートテンプレートの更新系ユースケースを定義するインターフェース。 */
public interface RouteTemplateCommandUseCase {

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
   * @param assigneeUserId 特定ユーザー ID
   * @param assigneePositionId 特定役職 ID
   * @param conditionJson 条件分岐 JSON 文字列（null 可）
   * @return 更新されたステップ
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
