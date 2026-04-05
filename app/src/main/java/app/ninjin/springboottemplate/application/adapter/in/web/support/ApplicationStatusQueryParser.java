package app.ninjin.springboottemplate.application.adapter.in.web.support;

import app.ninjin.springboottemplate.application.application.port.in.dto.applications.ApplicationStatusDto;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * HTTP クエリパラメータ ({@code status}) を {@link ApplicationStatusDto} のフィルタ集合に変換する Web 層の parser。
 *
 * <p>Web 固有の規約（null・空文字・無効値を受け入れてデフォルトにフォールバック）を Web 層に閉じる。
 */
public final class ApplicationStatusQueryParser {

  private static final Set<ApplicationStatusDto> DEFAULT_STATUSES =
      Set.of(ApplicationStatusDto.DRAFT, ApplicationStatusDto.IN_PROGRESS);

  private ApplicationStatusQueryParser() {}

  /**
   * ステータスのクエリパラメータを解析してフィルタ集合に変換する。
   *
   * @param status HTTP クエリの status 値（null・空文字・無効値は DRAFT/IN_PROGRESS にフォールバック）
   * @return フィルタに使う {@link ApplicationStatusDto} の集合
   */
  public static Set<ApplicationStatusDto> parse(@Nullable String status) {
    if (status == null || status.isBlank()) {
      return DEFAULT_STATUSES;
    }
    try {
      return Set.of(ApplicationStatusDto.valueOf(status));
    } catch (IllegalArgumentException e) {
      return DEFAULT_STATUSES;
    }
  }
}
