package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.util.List;
import java.util.Set;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** applications および application_form_values テーブルへの MyBatis マッパー。 */
@Mapper
interface ApplicationMapper {

  Long insert(
      @Param("applicationTypeId") Long applicationTypeId,
      @Param("applicantId") Long applicantId,
      @Param("title") String title);

  int updateTitleAndStatus(
      @Param("id") Long id, @Param("title") String title, @Param("status") String status);

  int updateStatus(@Param("id") Long id, @Param("status") String status);

  @Nullable ApplicationRow findById(Long id);

  List<ApplicationSummaryRow> findByApplicantId(
      @Param("applicantId") Long applicantId,
      @Param("statuses") Set<String> statuses,
      @Param("offset") int offset,
      @Param("limit") int limit);

  long countByApplicantId(
      @Param("applicantId") Long applicantId, @Param("statuses") Set<String> statuses);

  void upsertFormValue(
      @Param("applicationId") Long applicationId,
      @Param("formFieldDefinitionId") Long formFieldDefinitionId,
      @Param("value") @Nullable String value);

  List<ApplicationFormValueRow> findFormValuesByApplicationId(Long applicationId);

  /** 申請一覧用のサマリー行。 */
  record ApplicationSummaryRow(
      Long id,
      String title,
      String applicationTypeName,
      String status,
      java.time.OffsetDateTime createdAt) {}
}
