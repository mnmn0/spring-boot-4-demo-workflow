package app.ninjin.springboottemplate.application.application.port.in.dto.approvals;

import java.util.List;

/**
 * ページネーション付き承認待ち一覧を表す DTO。
 *
 * @param items 承認待ちサマリーのリスト
 * @param totalCount 全件数
 * @param currentPage 現在のページ番号（1始まり）
 * @param totalPages 全ページ数
 */
public record PendingApprovalPageDto(
    List<PendingApprovalSummaryDto> items, long totalCount, int currentPage, int totalPages) {

  public PendingApprovalPageDto {
    items = List.copyOf(items);
  }
}
