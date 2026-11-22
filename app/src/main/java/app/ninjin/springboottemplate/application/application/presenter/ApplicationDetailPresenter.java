package app.ninjin.springboottemplate.application.application.presenter;

import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationDetailDto;
import app.ninjin.springboottemplate.auth.api.AuthenticatedUserHolder;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/** 申請詳細画面向けのPresenter。ドメイン詳細とログインユーザーを結合してView用データを組み立てる。 */
@Component
@RequiredArgsConstructor
public class ApplicationDetailPresenter {

  private final AuthenticatedUserHolder authenticatedUserHolder;

  /**
   * 申請詳細画面向けのViewデータを組み立てる。
   *
   * @param detail ユースケースが返す申請詳細
   * @return 画面表示用のViewデータ
   */
  public ApplicationDetailView toView(ApplicationDetailDto detail) {
    Long currentUserId = authenticatedUserHolder.getCurrentUserId();
    return new ApplicationDetailView(
        detail,
        detail.canApprove(currentUserId),
        detail.canResubmit(currentUserId),
        detail.currentStepType(currentUserId),
        detail.currentStepOrder(currentUserId));
  }

  /**
   * 申請詳細画面表示用の値オブジェクト。
   *
   * @param detail 申請詳細
   * @param canApprove 現在のユーザーが承認できるか
   * @param canResubmit 現在のユーザーが再申請できるか
   * @param currentStepType 現在のステップ種別名（担当者でない場合は null）
   * @param currentStepOrder 現在のステップ順序（担当者でない場合は -1）
   */
  public record ApplicationDetailView(
      ApplicationDetailDto detail,
      boolean canApprove,
      boolean canResubmit,
      @Nullable String currentStepType,
      int currentStepOrder) {}
}
