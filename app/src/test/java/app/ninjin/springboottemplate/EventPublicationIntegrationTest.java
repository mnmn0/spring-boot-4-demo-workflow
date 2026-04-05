package app.ninjin.springboottemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Spring Modulith JDBC 永続イベント機構の起動時動作を検証する。
 *
 * <p>本テストは次を確認する。
 *
 * <ul>
 *   <li>Flyway V15 + V17 によって `event_publication` テーブルが Modulith の V2 スキーマと一致すること
 *   <li>Modulith が起動時に発行する SELECT と同等のクエリが `BadSqlGrammarException` を起こさないこと
 * </ul>
 *
 * <p>このテストが通れば、`./gradlew clean test` 時に EVENT_PUBLICATION 関連の BadSqlGrammar 警告が 発生しないことが保証される。
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@DisplayName("Spring Modulith JDBC 永続イベント機構")
class EventPublicationIntegrationTest {

  @Autowired JdbcTemplate jdbcTemplate;

  @Test
  @DisplayName("event_publication テーブルが V2 スキーマ（9カラム）で存在すること")
  void eventPublicationTableHasV2Schema() {
    Integer columnCount =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'event_publication' AND table_schema = 'public'",
            Integer.class);
    assertThat(columnCount).as("event_publication テーブルは V2 スキーマの 9 カラムを持つべき").isEqualTo(9);

    String columnsCsv =
        jdbcTemplate.queryForObject(
            "SELECT STRING_AGG(column_name, ',' ORDER BY column_name) "
                + "FROM information_schema.columns WHERE table_name = 'event_publication' AND table_schema = 'public'",
            String.class);
    assertThat(columnsCsv)
        .contains("id")
        .contains("listener_id")
        .contains("event_type")
        .contains("serialized_event")
        .contains("publication_date")
        .contains("completion_date")
        .contains("status")
        .contains("completion_attempts")
        .contains("last_resubmission_date");
  }

  @Test
  @DisplayName("Modulith が発行する SELECT クエリと同等の SQL が BadSqlGrammarException を起こさないこと")
  void modulithSelectQueriesWorkAgainstTable() {
    // Modulith V2 レポジトリが発行する SELECT 相当のクエリが通ることを検証する。
    // これらが BadSqlGrammarException を起こさないことを確認することで、起動時／シャットダウン時の
    // レジストリ問い合わせで警告が出ない状態を保証する。

    assertThatCode(
            () ->
                jdbcTemplate.queryForList(
                    "SELECT ID, COMPLETION_DATE, EVENT_TYPE, LISTENER_ID, PUBLICATION_DATE, "
                        + "SERIALIZED_EVENT, STATUS, COMPLETION_ATTEMPTS, LAST_RESUBMISSION_DATE "
                        + "FROM EVENT_PUBLICATION "
                        + "WHERE STATUS IS NULL AND COMPLETION_DATE IS NULL"))
        .doesNotThrowAnyException();

    assertThatCode(
            () ->
                jdbcTemplate.queryForObject(
                    "SELECT COUNT(ID) FROM EVENT_PUBLICATION WHERE STATUS = 'COMPLETED'",
                    Integer.class))
        .doesNotThrowAnyException();
  }
}
