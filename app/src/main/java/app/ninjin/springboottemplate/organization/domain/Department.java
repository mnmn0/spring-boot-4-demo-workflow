package app.ninjin.springboottemplate.organization.domain;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/** 部署ドメインレコード。Materialized Path パターンで階層構造を管理する。 */
public record Department(
    Long id,
    String name,
    @Nullable Long parentDepartmentId,
    String path,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {

  public int depth() {
    return (int) path.chars().filter(c -> c == '/').count() - 1;
  }
}
