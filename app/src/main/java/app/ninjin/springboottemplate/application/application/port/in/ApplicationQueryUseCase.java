package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository.ApplicationTypeReference;
import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import app.ninjin.springboottemplate.application.domain.ApprovalRoute;
import app.ninjin.springboottemplate.application.domain.ApprovalStep;
import app.ninjin.springboottemplate.application.domain.ApprovalStepStatus;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * 申請の参照系ユースケースを定義するインターフェース。
 *
 * <p>申請詳細の取得、一覧取得、フォーム表示用データの組み立てを扱う。
 */
public interface ApplicationQueryUseCase {

  /**
   * 申請の詳細（フォーム入力値 + 承認ルート + ステップ一覧）を取得する。
   *
   * @param applicationId 申請 ID
   * @return 申請詳細
   * @throws app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException
   *     申請が見つからない場合
   */
  ApplicationDetail findDetailById(Long applicationId);

  /**
   * 指定ユーザーの申請一覧をページネーション付きで取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @param status フィルタするステータス名（null・空文字列・無効値の場合はDRAFT/IN_PROGRESSが使われる）
   * @param page ページ番号（1始まり）
   * @return ページネーション付き申請一覧
   */
  ApplicationPage listByApplicant(Long applicantId, @Nullable String status, int page);

  /**
   * 新規申請フォーム表示用のデータを取得する。
   *
   * @param applicationTypeId 選択された申請種別 ID（未選択の場合は null）
   * @return 新規フォームデータ
   */
  NewFormData getNewFormData(@Nullable Long applicationTypeId);

  /**
   * 申請編集フォーム表示用のデータを取得する。
   *
   * @param applicationId 申請 ID
   * @param applicantId 申請者のユーザー ID（所有権チェック用）
   * @return 編集フォームデータ
   * @throws app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException
   *     申請が見つからない場合
   * @throws IllegalArgumentException 申請の所有者でない場合
   */
  EditFormData getEditFormData(Long applicationId, Long applicantId);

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
      Map<Long, String> stepAssigneeNames) {

    /** 指定ユーザーが現在のステップの承認者かどうかを判定する。 */
    public boolean canApprove(Long currentUserId) {
      if (application.status() != ApplicationStatus.IN_PROGRESS) {
        return false;
      }
      return findCurrentStepFor(currentUserId).isPresent();
    }

    /** 指定ユーザーが差し戻された申請を再申請できるかどうかを判定する。 */
    public boolean canResubmit(Long currentUserId) {
      return application.status() == ApplicationStatus.SENT_BACK
          && application.applicantId().equals(currentUserId);
    }

    /** 指定ユーザーに対する現在のステップの承認種別名を取得する。 */
    public @Nullable String currentStepType(Long currentUserId) {
      return findCurrentStepFor(currentUserId).map(s -> s.approvalType().name()).orElse(null);
    }

    /** 指定ユーザーに対する現在のステップ順序を取得する。 */
    public int currentStepOrder(Long currentUserId) {
      return findCurrentStepFor(currentUserId).map(ApprovalStep::stepOrder).orElse(-1);
    }

    private java.util.Optional<ApprovalStep> findCurrentStepFor(Long userId) {
      return approvalSteps.stream()
          .filter(s -> s.status() == ApprovalStepStatus.CURRENT && s.assigneeId().equals(userId))
          .findFirst();
    }
  }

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
      OffsetDateTime createdAt) {}

  /**
   * 新規申請フォーム表示用データ。
   *
   * @param applicationTypes 有効な申請種別リスト
   * @param formFields 選択された申請種別のフォームフィールド定義リスト
   * @param selectedTypeId 選択された申請種別 ID
   */
  record NewFormData(
      List<ApplicationTypeReference> applicationTypes,
      List<FormFieldReference> formFields,
      @Nullable Long selectedTypeId) {}

  /**
   * 申請編集フォーム表示用データ。
   *
   * @param application 申請
   * @param applicationTypeName 申請種別名
   * @param formFields フォームフィールド定義リスト
   * @param formValueMap フォームフィールド定義 ID → 入力値のマップ
   */
  record EditFormData(
      Application application,
      String applicationTypeName,
      List<FormFieldReference> formFields,
      Map<Long, String> formValueMap) {

    /** 申請が編集可能なステータスかどうかを判定する。 */
    public boolean canEdit() {
      return application.status() == ApplicationStatus.DRAFT
          || application.status() == ApplicationStatus.SENT_BACK;
    }
  }
}
