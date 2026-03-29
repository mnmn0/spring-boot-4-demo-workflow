package app.ninjin.springboottemplate.application.application.port.out;

import app.ninjin.springboottemplate.application.domain.Application;
import app.ninjin.springboottemplate.application.domain.ApplicationFormValue;
import app.ninjin.springboottemplate.application.domain.ApplicationStatus;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/** 申請およびフォーム入力値の永続化を担う出力ポート。 */
public interface ApplicationRepository {

  Long insert(Long applicationTypeId, Long applicantId, String title);

  int updateTitleAndStatus(Long id, String title, ApplicationStatus status);

  int updateStatus(Long id, ApplicationStatus status);

  Optional<Application> findById(Long id);

  List<ApplicationSummaryRow> findByApplicantId(
      Long applicantId, Set<ApplicationStatus> statuses, int offset, int limit);

  long countByApplicantId(Long applicantId, Set<ApplicationStatus> statuses);

  void upsertFormValue(Long applicationId, Long formFieldDefinitionId, @Nullable String value);

  List<ApplicationFormValue> findFormValuesByApplicationId(Long applicationId);

  /**
   * 申請一覧の DB 行レコード。
   *
   * @param id 申請 ID
   * @param title タイトル
   * @param applicationTypeName 申請種別名
   * @param status ステータス文字列
   * @param createdAt 作成日時
   */
  record ApplicationSummaryRow(
      Long id,
      String title,
      String applicationTypeName,
      String status,
      java.time.OffsetDateTime createdAt) {}
}
