package app.ninjin.springboottemplate.notification.application.port.in.dto;

import java.util.List;

/**
 * ページネーション付き通知一覧。
 *
 * @param items 通知サマリーのリスト
 * @param totalCount 全件数
 * @param currentPage 現在のページ番号（1始まり）
 * @param totalPages 全ページ数
 */
public record NotificationPage(
    List<NotificationSummary> items, long totalCount, int currentPage, int totalPages) {

  public NotificationPage {
    items = List.copyOf(items);
  }
}
