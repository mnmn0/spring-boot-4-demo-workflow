package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** 代理承認設定に関するユースケースを定義するインターフェース。 */
public interface ProxyApprovalUseCase {

  /**
   * 代理承認設定一覧画面の表示に必要なデータを取得する。
   *
   * @param currentUserId 現在のユーザー ID
   * @return 一覧表示データ
   */
  ProxyApprovalListData loadListData(Long currentUserId);

  /**
   * 代理承認設定一覧画面の表示データ。
   *
   * @param proxyApprovals 代理承認設定のリスト
   * @param userNames ユーザー ID → ユーザー名のマップ
   * @param currentUserId 現在のユーザー ID
   * @param users ユーザー選択肢のリスト
   */
  record ProxyApprovalListData(
      List<ProxyApproval> proxyApprovals,
      Map<Long, String> userNames,
      Long currentUserId,
      List<ApplicantReferenceRepository.UserReference> users) {}

  /**
   * 代理承認設定を新規作成する。
   *
   * @param originalUserId 元の承認者のユーザー ID
   * @param proxyUserId 代理者のユーザー ID
   * @param startDate 有効期間開始日
   * @param endDate 有効期間終了日
   * @return 作成された代理承認設定
   */
  ProxyApproval create(
      Long originalUserId, Long proxyUserId, LocalDate startDate, LocalDate endDate);

  /**
   * 代理承認設定を更新する。
   *
   * @param id 代理承認設定 ID
   * @param proxyUserId 代理者のユーザー ID
   * @param startDate 有効期間開始日
   * @param endDate 有効期間終了日
   * @param requesterId リクエスト元のユーザー ID（権限チェック用）
   * @param isAdmin 管理者かどうか
   */
  void update(
      Long id,
      Long proxyUserId,
      LocalDate startDate,
      LocalDate endDate,
      Long requesterId,
      boolean isAdmin);

  /**
   * 代理承認設定を削除する。
   *
   * @param id 代理承認設定 ID
   * @param requesterId リクエスト元のユーザー ID（権限チェック用）
   * @param isAdmin 管理者かどうか
   */
  void delete(Long id, Long requesterId, boolean isAdmin);

  /**
   * 指定されたユーザーの代理承認設定一覧を取得する。
   *
   * @param originalUserId 元の承認者のユーザー ID
   * @return 代理承認設定のリスト
   */
  List<ProxyApproval> findByOriginalUserId(Long originalUserId);

  /**
   * 指定された ID の代理承認設定を取得する。
   *
   * @param id 代理承認設定 ID
   * @return 代理承認設定
   */
  ProxyApproval findById(Long id);
}
