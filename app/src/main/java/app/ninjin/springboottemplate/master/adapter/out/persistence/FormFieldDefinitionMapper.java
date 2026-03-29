package app.ninjin.springboottemplate.master.adapter.out.persistence;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** フォームフィールド定義テーブルに対する MyBatis マッパーインターフェース。 */
@Mapper
interface FormFieldDefinitionMapper {

  List<FormFieldDefinitionRow> findByApplicationTypeId(
      @Param("applicationTypeId") Long applicationTypeId);

  @Nullable FormFieldDefinitionRow findById(@Param("id") Long id);

  boolean existsByApplicationTypeIdAndFieldName(
      @Param("applicationTypeId") Long applicationTypeId, @Param("fieldName") String fieldName);

  boolean existsByApplicationTypeIdAndFieldNameExcludingId(
      @Param("applicationTypeId") Long applicationTypeId,
      @Param("fieldName") String fieldName,
      @Param("id") Long id);

  Long insert(
      @Param("applicationTypeId") Long applicationTypeId,
      @Param("fieldName") String fieldName,
      @Param("label") String label,
      @Param("fieldType") String fieldType,
      @Param("required") boolean required,
      @Param("options") @Nullable String options,
      @Param("usedForCondition") boolean usedForCondition);

  int update(
      @Param("id") Long id,
      @Param("fieldName") String fieldName,
      @Param("label") String label,
      @Param("fieldType") String fieldType,
      @Param("required") boolean required,
      @Param("options") @Nullable String options,
      @Param("usedForCondition") boolean usedForCondition);

  int softDelete(@Param("id") Long id);

  int updateOrder(
      @Param("id") Long id,
      @Param("applicationTypeId") Long applicationTypeId,
      @Param("fieldOrder") int fieldOrder);
}
