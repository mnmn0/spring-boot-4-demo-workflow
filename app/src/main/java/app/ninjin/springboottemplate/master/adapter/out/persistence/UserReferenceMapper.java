package app.ninjin.springboottemplate.master.adapter.out.persistence;

import app.ninjin.springboottemplate.master.application.port.out.UserReferenceRepository.UserReference;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** ユーザー参照用の MyBatis マッパーインターフェース。 */
@Mapper
interface UserReferenceMapper {

  boolean existsById(@Param("id") Long id);

  @Nullable String findNameById(@Param("id") Long id);

  List<UserReference> findAllEnabled();
}
