package app.ninjin.springboottemplate.master.adapter.out.persistence;

import java.time.OffsetDateTime;
import org.jspecify.annotations.NullUnmarked;

/** MyBatis マッパーからルートテンプレートの結果を受け取るための行オブジェクト。 */
@NullUnmarked
record RouteTemplateRow(
    Long id, Long applicationTypeId, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
