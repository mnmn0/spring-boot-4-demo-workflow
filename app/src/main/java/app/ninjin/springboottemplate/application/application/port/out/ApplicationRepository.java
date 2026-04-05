package app.ninjin.springboottemplate.application.application.port.out;

import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationFormValue;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/** 申請およびフォーム入力値の永続化を担う出力ポート。 */
public interface ApplicationRepository {

  /**
   * 新しい申請を挿入し、生成された ID を返す。
   *
   * @param applicationTypeId 申請種別 ID
   * @param applicantId 申請者のユーザー ID
   * @param title 申請タイトル
   * @return 生成された申請 ID
   */
  Long insert(Long applicationTypeId, Long applicantId, String title);

  /**
   * 申請のタイトルとステータスを更新し、更新件数を返す。
   *
   * @param id 申請 ID
   * @param title 新しいタイトル
   * @param status 新しいステータス
   * @return 更新件数
   */
  int updateTitleAndStatus(Long id, String title, ApplicationStatus status);

  /**
   * 申請のステータスを更新し、更新件数を返す。
   *
   * @param id 申請 ID
   * @param status 新しいステータス
   * @return 更新件数
   */
  int updateStatus(Long id, ApplicationStatus status);

  /**
   * 指定された ID の申請を取得する。
   *
   * @param id 申請 ID
   * @return 申請（存在しない場合は空）
   */
  Optional<Application> findById(Long id);

  /**
   * 指定された申請者の申請一覧をステータスフィルタ付きで取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @param statuses フィルタするステータスの集合
   * @param offset オフセット
   * @param limit 取得件数
   * @return 申請サマリー行のリスト（updated_at 降順）
   */
  List<ApplicationSummaryRow> findByApplicantId(
      Long applicantId, Set<ApplicationStatus> statuses, int offset, int limit);

  /**
   * 指定された申請者の申請一覧をフィルタ付きで取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @param statuses フィルタするステータスの集合
   * @param applicationTypeId 申請種別 ID（null の場合はフィルタなし）
   * @param dateFrom 申請日(From)（null の場合はフィルタなし）
   * @param dateTo 申請日(To)（null の場合はフィルタなし）
   * @param offset オフセット
   * @param limit 取得件数
   * @return 申請サマリー行のリスト
   */
  List<ApplicationSummaryRow> findByApplicantIdFiltered(
      Long applicantId,
      Set<ApplicationStatus> statuses,
      @Nullable Long applicationTypeId,
      @Nullable LocalDate dateFrom,
      @Nullable LocalDate dateTo,
      int offset,
      int limit);

  /**
   * 指定された申請者の申請件数をフィルタ付きで取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @param statuses フィルタするステータスの集合
   * @param applicationTypeId 申請種別 ID（null の場合はフィルタなし）
   * @param dateFrom 申請日(From)（null の場合はフィルタなし）
   * @param dateTo 申請日(To)（null の場合はフィルタなし）
   * @return 申請件数
   */
  long countByApplicantIdFiltered(
      Long applicantId,
      Set<ApplicationStatus> statuses,
      @Nullable Long applicationTypeId,
      @Nullable LocalDate dateFrom,
      @Nullable LocalDate dateTo);

  /**
   * 指定された申請者の申請件数をステータスフィルタ付きで取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @param statuses フィルタするステータスの集合
   * @return 申請件数
   */
  long countByApplicantId(Long applicantId, Set<ApplicationStatus> statuses);

  /**
   * 指定された申請者の申請件数をステータス別にグループ化して取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @return ステータス文字列 → 件数のマップ
   */
  java.util.Map<String, Long> countByApplicantIdGroupedByStatus(Long applicantId);

  /**
   * 指定された申請者の直近の申請を取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @param limit 取得件数
   * @return 申請サマリー行のリスト（updated_at 降順）
   */
  List<ApplicationSummaryRow> findRecentByApplicantId(Long applicantId, int limit);

  /**
   * フォーム入力値を挿入または更新する（UPSERT）。
   *
   * @param applicationId 申請 ID
   * @param formFieldDefinitionId フォームフィールド定義 ID
   * @param value 入力値
   */
  void upsertFormValue(Long applicationId, Long formFieldDefinitionId, @Nullable String value);

  /**
   * 指定された申請のフォーム入力値一覧を取得する。
   *
   * @param applicationId 申請 ID
   * @return フォーム入力値のリスト
   */
  List<ApplicationFormValue> findFormValuesByApplicationId(Long applicationId);

  /**
   * 申請一覧の DB 行レコード。
   *
   * @param id 申請 ID
   * @param title タイトル
   * @param applicationTypeName 申請種別名
   * @param status ステータス文字列
   * @param createdAt 作成日時
   */
  record ApplicationSummaryRow(
      Long id,
      String title,
      String applicationTypeName,
      String status,
      java.time.OffsetDateTime createdAt) {}
}
