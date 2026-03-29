package app.ninjin.springboottemplate.application.application.port.out;

import app.ninjin.springboottemplate.application.domain.ProxyApproval;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** 代理承認設定の永続化を担う出力ポート。 */
public interface ProxyApprovalRepository {

  /**
   * 代理承認設定を挿入し、生成された ID を返す。
   *
   * @param originalUserId 元の承認者のユーザー ID
   * @param proxyUserId 代理者のユーザー ID
   * @param startDate 有効期間開始日
   * @param endDate 有効期間終了日
   * @return 生成された代理承認設定 ID
   */
  Long insert(Long originalUserId, Long proxyUserId, LocalDate startDate, LocalDate endDate);

  /**
   * 代理承認設定を更新する。
   *
   * @param id 代理承認設定 ID
   * @param proxyUserId 代理者のユーザー ID
   * @param startDate 有効期間開始日
   * @param endDate 有効期間終了日
   * @return 更新件数
   */
  int update(Long id, Long proxyUserId, LocalDate startDate, LocalDate endDate);

  /**
   * 代理承認設定を削除する。
   *
   * @param id 代理承認設定 ID
   * @return 削除件数
   */
  int delete(Long id);

  /**
   * 指定された ID の代理承認設定を取得する。
   *
   * @param id 代理承認設定 ID
   * @return 代理承認設定（存在しない場合は空）
   */
  Optional<ProxyApproval> findById(Long id);

  /**
   * 指定されたユーザーが元の承認者である代理承認設定一覧を取得する。
   *
   * @param originalUserId 元の承認者のユーザー ID
   * @return 代理承認設定のリスト（start_date 昇順）
   */
  List<ProxyApproval> findByOriginalUserId(Long originalUserId);

  /**
   * 指定されたユーザーが代理者として有効な代理承認設定一覧を取得する。
   *
   * @param proxyUserId 代理者のユーザー ID
   * @param date 基準日
   * @return 代理承認設定のリスト
   */
  List<ProxyApproval> findActiveByProxyUserId(Long proxyUserId, LocalDate date);

  /**
   * 指定された元の承認者について、期間が重複する代理承認設定が存在するかチェックする。
   *
   * @param originalUserId 元の承認者のユーザー ID
   * @param startDate 有効期間開始日
   * @param endDate 有効期間終了日
   * @param excludeId 除外する代理承認設定 ID（更新時に自身を除外するため、新規作成時は null）
   * @return 重複が存在する場合 true
   */
  boolean existsOverlap(
      Long originalUserId, LocalDate startDate, LocalDate endDate, @Nullable Long excludeId);

  /**
   * 指定されたユーザーが既に他ユーザーの代理元として設定されているかチェックする（循環代理防止用）。
   *
   * @param proxyUserId 代理者のユーザー ID
   * @return 循環代理になる場合 true
   */
  boolean existsAsOriginalUser(Long proxyUserId);
}
