package app.ninjin.springboottemplate.master.application.port.out;

import app.ninjin.springboottemplate.master.domain.ApprovalType;
import app.ninjin.springboottemplate.master.domain.RouteTemplate;
import app.ninjin.springboottemplate.master.domain.RouteTemplateStep;
import app.ninjin.springboottemplate.master.domain.StepType;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** ルートテンプレートの永続化を担うリポジトリポート。 */
public interface RouteTemplateRepository {

  /**
   * 指定された申請種別のルートテンプレートを取得する。
   *
   * @param applicationTypeId 申請種別 ID
   * @return ルートテンプレート（存在しない場合は空）
   */
  Optional<RouteTemplate> findByApplicationTypeId(Long applicationTypeId);

  /**
   * 指定された申請種別のルートテンプレートが存在するか確認する。
   *
   * @param applicationTypeId 申請種別 ID
   * @return 存在する場合は true
   */
  boolean existsByApplicationTypeId(Long applicationTypeId);

  /**
   * 新しいルートテンプレートを挿入し、生成された ID を返す。
   *
   * @param applicationTypeId 申請種別 ID
   * @return 生成されたルートテンプレート ID
   */
  Long insert(Long applicationTypeId);

  /**
   * 指定されたルートテンプレートのステップ一覧を取得する（step_order 昇順）。
   *
   * @param routeTemplateId ルートテンプレート ID
   * @return ステップのリスト
   */
  List<RouteTemplateStep> findStepsByRouteTemplateId(Long routeTemplateId);

  /**
   * 指定された ID のステップを取得する。
   *
   * @param id ステップ ID
   * @return ステップ（存在しない場合は空）
   */
  Optional<RouteTemplateStep> findStepById(Long id);

  /**
   * 指定されたルートテンプレートのステップ数を返す。
   *
   * @param routeTemplateId ルートテンプレート ID
   * @return ステップ数
   */
  int countStepsByRouteTemplateId(Long routeTemplateId);

  /**
   * 新しいステップを挿入し、生成された ID を返す。step_order は SQL 側で自動計算される。
   *
   * @param routeTemplateId ルートテンプレート ID
   * @param stepType ステップ種別
   * @param approvalType 承認タイプ
   * @param assigneeUserId 特定ユーザー ID（SPECIFIC_USER の場合のみ）
   * @param assigneePositionId 特定役職 ID（SPECIFIC_ROLE の場合のみ）
   * @param conditionJson 条件分岐 JSON 文字列（null 可）
   * @return 生成されたステップ ID
   */
  Long insertStep(
      Long routeTemplateId,
      StepType stepType,
      ApprovalType approvalType,
      @Nullable Long assigneeUserId,
      @Nullable Long assigneePositionId,
      @Nullable String conditionJson);

  /**
   * ステップを更新し、更新件数を返す。
   *
   * @param id ステップ ID
   * @param stepType ステップ種別
   * @param approvalType 承認タイプ
   * @param assigneeUserId 特定ユーザー ID（SPECIFIC_USER の場合のみ）
   * @param assigneePositionId 特定役職 ID（SPECIFIC_ROLE の場合のみ）
   * @param conditionJson 条件分岐 JSON 文字列（null 可）
   * @return 更新件数
   */
  int updateStep(
      Long id,
      StepType stepType,
      ApprovalType approvalType,
      @Nullable Long assigneeUserId,
      @Nullable Long assigneePositionId,
      @Nullable String conditionJson);

  /**
   * ステップを削除し、削除件数を返す。
   *
   * @param id ステップ ID
   * @return 削除件数
   */
  int deleteStep(Long id);

  /**
   * ステップの並び順を更新し、更新件数を返す。
   *
   * @param id ステップ ID
   * @param routeTemplateId ルートテンプレート ID（所有権チェック用）
   * @param stepOrder 新しい並び順
   * @return 更新件数
   */
  int updateStepOrder(Long id, Long routeTemplateId, int stepOrder);
}
