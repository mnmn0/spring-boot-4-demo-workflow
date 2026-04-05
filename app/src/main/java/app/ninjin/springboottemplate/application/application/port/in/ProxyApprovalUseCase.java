package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalListDataDto;
import java.time.LocalDate;
import java.util.List;

/** 代理承認設定に関するユースケースを定義するインターフェース。 */
public interface ProxyApprovalUseCase {

  /**
   * 代理承認設定一覧画面の表示に必要なデータを取得する。
   *
   * @param currentUserId 現在のユーザー ID
   * @return 一覧表示データ
   */
  ProxyApprovalListDataDto loadListData(Long currentUserId);

  /**
   * 代理承認設定を新規作成する。
   *
   * @param originalUserId 元の承認者のユーザー ID
   * @param proxyUserId 代理者のユーザー ID
   * @param startDate 有効期間開始日
   * @param endDate 有効期間終了日
   * @return 作成された代理承認設定
   */
  ProxyApprovalDto create(
      Long originalUserId, Long proxyUserId, LocalDate startDate, LocalDate endDate);

  /**
   * 代理承認設定を更新する。権限チェック(自身のものか管理者か)は実装内部で行う。
   *
   * @param id 代理承認設定 ID
   * @param proxyUserId 代理者のユーザー ID
   * @param startDate 有効期間開始日
   * @param endDate 有効期間終了日
   */
  void update(Long id, Long proxyUserId, LocalDate startDate, LocalDate endDate);

  /**
   * 代理承認設定を削除する。権限チェック(自身のものか管理者か)は実装内部で行う。
   *
   * @param id 代理承認設定 ID
   */
  void delete(Long id);

  /**
   * 指定されたユーザーの代理承認設定一覧を取得する。
   *
   * @param originalUserId 元の承認者のユーザー ID
   * @return 代理承認設定のリスト
   */
  List<ProxyApprovalDto> findByOriginalUserId(Long originalUserId);

  /**
   * 指定された ID の代理承認設定を取得する。
   *
   * @param id 代理承認設定 ID
   * @return 代理承認設定
   */
  ProxyApprovalDto findById(Long id);
}
