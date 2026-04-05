package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import java.time.LocalDate;

/**
 * 代理承認設定に関する更新系ユースケースを定義するインターフェース。
 *
 * <p>更新・削除の呼び出し元権限チェック(自身の設定か管理者か)は実装内部で解決する。
 */
public interface ProxyApprovalCommandUseCase {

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
   * 代理承認設定を更新する。権限チェック(自身のものか管理者か)は内部で行う。
   *
   * @param id 代理承認設定 ID
   * @param proxyUserId 代理者のユーザー ID
   * @param startDate 有効期間開始日
   * @param endDate 有効期間終了日
   */
  void update(Long id, Long proxyUserId, LocalDate startDate, LocalDate endDate);

  /**
   * 代理承認設定を削除する。権限チェック(自身のものか管理者か)は内部で行う。
   *
   * @param id 代理承認設定 ID
   */
  void delete(Long id);
}
