package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.application.port.out.ApplicantReferenceRepository;
import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import java.util.List;
import java.util.Map;

/** 代理承認設定の参照系ユースケースを定義するインターフェース。 */
public interface ProxyApprovalQueryUseCase {

  /**
   * 代理承認設定一覧画面の表示に必要なデータを取得する。
   *
   * @param currentUserId 現在のユーザー ID
   * @return 一覧表示データ
   */
  ProxyApprovalListData loadListData(Long currentUserId);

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
}
