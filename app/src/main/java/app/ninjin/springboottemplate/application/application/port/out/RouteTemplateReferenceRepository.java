package app.ninjin.springboottemplate.application.application.port.out;

import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * ルートテンプレート参照のための出力ポート。application モジュールが route_templates および route_template_steps
 * テーブルを疎結合で参照するために使用する。
 */
public interface RouteTemplateReferenceRepository {

  /**
   * 指定された申請種別のルートテンプレート ID を取得する。
   *
   * @param applicationTypeId 申請種別 ID
   * @return ルートテンプレート ID（存在しない場合は空）
   */
  Optional<Long> findRouteTemplateIdByApplicationTypeId(Long applicationTypeId);

  /**
   * 指定されたルートテンプレートのステップ一覧を取得する（step_order 昇順）。
   *
   * @param routeTemplateId ルートテンプレート ID
   * @return ステップ参照のリスト
   */
  List<RouteTemplateStepReference> findStepsByRouteTemplateId(Long routeTemplateId);

  /**
   * ルートテンプレートステップ参照レコード。
   *
   * @param id ステップ ID
   * @param stepOrder ステップ順序
   * @param stepType ステップ種別（SPECIFIC_USER, APPLICANT_MANAGER 等）
   * @param approvalType 承認タイプ（APPROVE, CIRCULATION）
   * @param assigneeUserId 特定ユーザー ID（SPECIFIC_USER の場合のみ）
   * @param assigneePositionId 特定役職 ID（SPECIFIC_ROLE の場合のみ）
   * @param conditionJson 条件分岐 JSON 文字列
   */
  record RouteTemplateStepReference(
      Long id,
      int stepOrder,
      String stepType,
      String approvalType,
      @Nullable Long assigneeUserId,
      @Nullable Long assigneePositionId,
      @Nullable String conditionJson) {}
}
