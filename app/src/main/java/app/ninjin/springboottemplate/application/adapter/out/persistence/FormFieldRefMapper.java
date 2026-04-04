package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.FormFieldReferenceRepository.FormFieldReference;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/** form_field_definitions テーブルの参照用 MyBatis マッパー。 */
@Mapper
interface FormFieldRefMapper {

  List<FormFieldReference> findByApplicationTypeId(Long applicationTypeId);
}
