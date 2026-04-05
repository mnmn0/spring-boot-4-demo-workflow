package app.ninjin.springboottemplate.application.application.port.in.dto.proxy;

import app.ninjin.springboottemplate.application.application.port.in.dto.shared.UserOptionDto;
import java.util.List;
import java.util.Map;

/**
 * 代理承認設定一覧画面の表示用 DTO。
 *
 * @param proxyApprovals 代理承認設定のリスト
 * @param userNames ユーザー ID → ユーザー名のマップ
 * @param currentUserId 現在のユーザー ID
 * @param users ユーザー選択肢のリスト
 */
public record ProxyApprovalListDataDto(
    List<ProxyApprovalDto> proxyApprovals,
    Map<Long, String> userNames,
    Long currentUserId,
    List<UserOptionDto> users) {

  public ProxyApprovalListDataDto {
    proxyApprovals = List.copyOf(proxyApprovals);
    userNames = Map.copyOf(userNames);
    users = List.copyOf(users);
  }
}
