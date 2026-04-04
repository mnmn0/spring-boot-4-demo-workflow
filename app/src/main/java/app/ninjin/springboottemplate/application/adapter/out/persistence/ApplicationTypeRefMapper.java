package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.ApplicationTypeReferenceRepository.ApplicationTypeReference;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.jspecify.annotations.Nullable;

/** application_types テーブルの参照用 MyBatis マッパー。 */
@Mapper
interface ApplicationTypeRefMapper {

  @Nullable ApplicationTypeReference findById(Long id);

  List<ApplicationTypeReference> findAllEnabled();
}
