package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationDto;
import java.util.Map;

/**
 * 申請の更新系ユースケースを定義するインターフェース。
 *
 * <p>申請の新規作成、下書き保存、提出を扱う。
 */
public interface ApplicationCommandUseCase {

  /**
   * 申請を新規作成する（下書き状態）。
   *
   * @param applicationTypeId 申請種別 ID
   * @param applicantId 申請者のユーザー ID
   * @param title 申請タイトル
   * @param formValues フォーム入力値（フォームフィールド定義 ID → 値）
   * @return 作成された申請
   */
  ApplicationDto create(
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
   * 差し戻された申請を再申請する。フォーム値を更新し、承認ルートを最初から進め直す。
   *
   * @param applicationId 申請 ID
   * @param applicantId 申請者のユーザー ID（所有権チェック用）
   * @param title 申請タイトル
   * @param formValues フォーム入力値（フォームフィールド定義 ID → 値）
   * @throws app.ninjin.springboottemplate.application.domain.ApplicationNotFoundException
   *     申請が見つからない場合
   * @throws app.ninjin.springboottemplate.application.domain.ApplicationNotSentBackException
   *     申請が差し戻し状態でない場合
   * @throws app.ninjin.springboottemplate.application.domain.NotApplicationOwnerException 申請者でない場合
   */
  void resubmit(Long applicationId, Long applicantId, String title, Map<Long, String> formValues);
}
