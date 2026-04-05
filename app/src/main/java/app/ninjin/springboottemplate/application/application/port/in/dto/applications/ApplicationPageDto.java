package app.ninjin.springboottemplate.application.application.port.in.dto.applications;

import java.util.List;

/**
 * ページネーション付き申請一覧を表す DTO。
 *
 * @param items 申請サマリーのリスト
 * @param totalCount 全件数
 * @param currentPage 現在のページ番号（1始まり）
 * @param totalPages 全ページ数
 */
public record ApplicationPageDto(
    List<ApplicationSummaryDto> items, long totalCount, int currentPage, int totalPages) {

  public ApplicationPageDto {
    items = List.copyOf(items);
  }
}
