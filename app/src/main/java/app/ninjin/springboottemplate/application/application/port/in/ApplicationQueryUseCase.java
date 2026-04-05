package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationDetailDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationPageDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationStatusDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationSummaryDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.ApplicationTypeInfoSummaryDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.EditFormDataDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.NewFormDataDto;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
  ApplicationDetailDto findDetailById(Long applicationId);

  /**
   * 指定ユーザーの申請一覧をページネーション付きで取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @param statuses フィルタするステータスの集合
   * @param page ページ番号（1始まり）
   * @return ページネーション付き申請一覧
   */
  default ApplicationPageDto listByApplicant(
      Long applicantId, Set<ApplicationStatusDto> statuses, int page) {
    return listByApplicant(applicantId, statuses, null, null, null, page);
  }

  /**
   * 指定ユーザーの申請一覧をフィルタ・ページネーション付きで取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @param statuses フィルタするステータスの集合
   * @param applicationTypeId 申請種別 ID（null の場合はフィルタなし）
   * @param dateFrom 申請日(From)（null の場合はフィルタなし）
   * @param dateTo 申請日(To)（null の場合はフィルタなし）
   * @param page ページ番号（1始まり）
   * @return ページネーション付き申請一覧
   */
  ApplicationPageDto listByApplicant(
      Long applicantId,
      Set<ApplicationStatusDto> statuses,
      @Nullable Long applicationTypeId,
      @Nullable LocalDate dateFrom,
      @Nullable LocalDate dateTo,
      int page);

  /**
   * 有効な申請種別を全件取得する。
   *
   * @return 申請種別のリスト
   */
  List<ApplicationTypeInfoSummaryDto> listApplicationTypes();

  /**
   * 指定ユーザーの申請件数をステータス別に取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @return ステータス → 件数のマップ
   */
  Map<ApplicationStatusDto, Long> countByApplicantGroupedByStatus(Long applicantId);

  /**
   * 指定ユーザーの直近の申請一覧を取得する。
   *
   * @param applicantId 申請者のユーザー ID
   * @param limit 取得件数
   * @return 申請サマリーのリスト
   */
  List<ApplicationSummaryDto> listRecentByApplicant(Long applicantId, int limit);

  /**
   * 新規申請フォーム表示用のデータを取得する。
   *
   * @param applicationTypeId 選択された申請種別 ID（未選択の場合は null）
   * @return 新規フォームデータ
   */
  NewFormDataDto getNewFormData(@Nullable Long applicationTypeId);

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
  EditFormDataDto getEditFormData(Long applicationId, Long applicantId);
}
