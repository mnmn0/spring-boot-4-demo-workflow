package app.ninjin.springboottemplate.application.application.port.in;

import java.util.Map;
import org.jspecify.annotations.Nullable;

/** 承認操作に関する更新系ユースケースを定義するインターフェース。 */
public interface ApprovalCommandUseCase {

  /**
   * 申請を承認する。現在のステップを APPROVED にし、次のステップに進める。
   *
   * @param applicationId 申請 ID
   * @param actorId 操作者のユーザー ID
   * @param proxyOriginalUserId 代理元のユーザー ID（代理承認でない場合は null）
   * @param comment コメント（任意）
   */
  void approve(
      Long applicationId,
      Long actorId,
      @Nullable Long proxyOriginalUserId,
      @Nullable String comment);

  /**
   * 申請を却下する。現在のステップと申請全体を REJECTED にする。
   *
   * @param applicationId 申請 ID
   * @param actorId 操作者のユーザー ID
   * @param proxyOriginalUserId 代理元のユーザー ID（代理承認でない場合は null）
   * @param comment コメント（必須）
   */
  void reject(Long applicationId, Long actorId, @Nullable Long proxyOriginalUserId, String comment);

  /**
   * 申請を差し戻す。指定ステップまで戻し、間のステップをリセットする。
   *
   * @param applicationId 申請 ID
   * @param actorId 操作者のユーザー ID
   * @param proxyOriginalUserId 代理元のユーザー ID（代理承認でない場合は null）
   * @param sendBackToStepOrder 差し戻し先ステップ順序（-1 の場合は申請者へ差し戻し）
   * @param comment コメント（必須）
   */
  void sendBack(
      Long applicationId,
      Long actorId,
      @Nullable Long proxyOriginalUserId,
      int sendBackToStepOrder,
      String comment);

  /**
   * 差し戻された申請を再申請する。フォーム値を更新し、全ステップを最初からやり直す。
   *
   * @param applicationId 申請 ID
   * @param applicantId 申請者のユーザー ID
   * @param title 申請タイトル
   * @param formValues フォーム入力値（フォームフィールド定義 ID → 値）
   */
  void resubmit(Long applicationId, Long applicantId, String title, Map<Long, String> formValues);

  /**
   * 回覧ステップを確認する。ステップを APPROVED にし、次のステップに進める。
   *
   * @param applicationId 申請 ID
   * @param actorId 操作者のユーザー ID
   * @param proxyOriginalUserId 代理元のユーザー ID（代理承認でない場合は null）
   */
  void circulate(Long applicationId, Long actorId, @Nullable Long proxyOriginalUserId);
}
