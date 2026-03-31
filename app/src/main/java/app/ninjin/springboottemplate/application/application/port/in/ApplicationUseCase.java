package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository.ApplicationTypeReference;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/** 申請に関するユースケースを定義するインターフェース。 */
public interface ApplicationUseCase {

  /**
   * 申請を新規作成する（下書き状態）。
   *
   * @param applicationTypeId 申請種別 ID
   * @param applicantId 申請者のユーザー ID
   * @param title 申請タイトル
   * @param formValues フォーム入力値（フォームフィールド定義 ID → 値）
   * @return 作成された申請
   */
  Application create(
      Long applicationTypeId, Long applicantId, String title, Map<Long, String> formValues);

  /**
   * 下書きの申請を保存する。
   *
   * @param applicationId 申請 ID
   * @param applicantId 申請者のユーザー ID（所有権チェック用）
   * @param title 申請タイトル
   * @param formValues フォーム入力値（フォームフィールド定義 ID → 値）
   */
  void saveDraft(Long applicationId, Long applicantId, String title, Map<Long, String> formValues);

  /**
   * 申請を提出する。ルートテンプレートから承認ルートを生成し、ステータスを IN_PROGRESS に変更する。
   *
   * @param applicationId 申請 ID
   * @param applicantId 申請者のユーザー ID（所有権チェック用）
   * @throws app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException
   *     申請が見つからない場合
   * @throws app.ninjin.springboottemplate.application.domain.ApplicationNotInDraftException
   *     申請が下書き状態でない場合
   * @throws app.ninjin.springboottemplate.application.domain.RouteTemplateNotConfiguredException
   *     ルートテンプレートが設定されていない場合
   * @throws app.ninjin.springboottemplate.application.domain.RouteResolutionFailedException
   *     動的ステップの担当者を解決できない場合
   */
  void submit(Long applicationId, Long applicantId);

  /**
   * 申請を ID で取得する。
   *
   * @param id 申請 ID
   * @return 申請
   * @throws app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException
   *     申請が見つからない場合
   */
  Application findById(Long id);

  /**
   * 申請の詳細（フォーム入力値 + 承認ルート + ステップ一覧）を取得する。
   *
   * @param applicationId 申請 ID
   * @return 申請詳細
   */
  ApplicationDetail findDetailById(Long applicationId);

  /**
   * 指定ユーザーの申請一覧をページネーション付きで取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @param statuses フィルタするステータスの集合
   * @param page ページ番号（1始まり）
   * @return ページネーション付き申請一覧
   */
  ApplicationPage listByApplicant(Long applicantId, Set<ApplicationStatus> statuses, int page);

  /**
   * 申請詳細を表す値オブジェクト。
   *
   * @param application 申請
   * @param applicationTypeName 申請種別名
   * @param applicantName 申請者名
   * @param formValues フォーム入力値の表示用リスト
   * @param approvalRoute 承認ルート（未提出の場合は null）
   * @param approvalSteps 承認ステップ一覧
   * @param stepAssigneeNames ステップ ID → 担当者名のマップ
   */
  record ApplicationDetail(
      Application application,
      String applicationTypeName,
      String applicantName,
      List<FormValueDisplay> formValues,
      @Nullable ApprovalRoute approvalRoute,
      List<ApprovalStep> approvalSteps,
      Map<Long, String> stepAssigneeNames) {}

  /**
   * ページネーション付き申請一覧を表す値オブジェクト。
   *
   * @param items 申請サマリーのリスト
   * @param totalCount 全件数
   * @param currentPage 現在のページ番号（1始まり）
   * @param totalPages 全ページ数
   */
  record ApplicationPage(
      List<ApplicationSummary> items, long totalCount, int currentPage, int totalPages) {}

  /**
   * 申請一覧の表示用サマリー。
   *
   * @param id 申請 ID
   * @param title タイトル
   * @param applicationTypeName 申請種別名
   * @param status ステータス
   * @param createdAt 作成日時
   */
  record ApplicationSummary(
      Long id,
      String title,
      String applicationTypeName,
      ApplicationStatus status,
      java.time.OffsetDateTime createdAt) {}

  /**
   * 新規申請フォーム用のデータを取得する。
   *
   * @param applicationTypeId 選択中の申請種別 ID（null の場合は最初の種別を選択）
   * @return 新規フォームデータ
   */
  NewFormData loadNewFormData(@Nullable Long applicationTypeId);

  /**
   * 新規申請フォーム用データ。
   *
   * @param applicationTypes 有効な申請種別のリスト
   * @param formFields 選択中の申請種別のフォームフィールド
   * @param selectedTypeId 選択中の申請種別 ID
   */
  record NewFormData(
      List<ApplicationTypeReference> applicationTypes,
      List<FormFieldReference> formFields,
      @Nullable Long selectedTypeId) {}

  /**
   * 申請編集フォーム用のデータを取得する。
   *
   * @param applicationId 申請 ID
   * @param applicantId 申請者のユーザー ID（所有権チェック用）
   * @return 編集フォームデータ
   * @throws app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException
   *     申請が見つからない場合
   */
  EditFormData loadEditFormData(Long applicationId, Long applicantId);

  /**
   * 申請編集フォーム用データ。
   *
   * @param application 申請
   * @param applicationTypeName 申請種別名
   * @param formFields フォームフィールド定義
   * @param formValues フォーム入力値（フォームフィールド定義 ID → 値）
   */
  record EditFormData(
      Application application,
      String applicationTypeName,
      List<FormFieldReference> formFields,
      Map<Long, String> formValues) {}

  /**
   * ユーザーの視点から申請詳細を取得する（承認可否フラグ付き）。
   *
   * @param applicationId 申請 ID
   * @param currentUserId 閲覧中のユーザー ID
   * @return 承認可否フラグ付き申請詳細
   * @throws app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException
   *     申請が見つからない場合
   */
  ApplicationDetailView findDetailForUser(Long applicationId, Long currentUserId);

  /**
   * ユーザー視点の申請詳細。承認・再申請の可否フラグを含む。
   *
   * @param detail 申請詳細
   * @param canApprove 現在ユーザーが承認可能か
   * @param canResubmit 現在ユーザーが再申請可能か
   * @param currentStepType 現在ステップの承認タイプ（承認不可の場合は null）
   * @param currentStepOrder 現在ステップの順序（承認不可の場合は -1）
   */
  record ApplicationDetailView(
      ApplicationDetail detail,
      boolean canApprove,
      boolean canResubmit,
      @Nullable String currentStepType,
      int currentStepOrder) {}
}
