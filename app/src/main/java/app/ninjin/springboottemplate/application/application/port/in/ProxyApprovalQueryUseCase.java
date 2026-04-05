package app.ninjin.springboottemplate.application.application.port.in;

import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalDto;
import app.ninjin.springboottemplate.application.application.port.in.dto.proxy.ProxyApprovalListDataDto;
import java.util.List;

/** 代理承認設定の参照系ユースケースを定義するインターフェース。 */
public interface ProxyApprovalQueryUseCase {

  /**
   * 代理承認設定一覧画面の表示に必要なデータを取得する。
   *
   * @param currentUserId 現在のユーザー ID
   * @return 一覧表示データ
   */
  ProxyApprovalListDataDto loadListData(Long currentUserId);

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
