package app.ninjin.springboottemplate.master.adapter.out.persistence;

import app.ninjin.springboottemplate.master.application.port.out.PositionReferenceRepository.PositionReference;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** 役職参照用の MyBatis マッパーインターフェース。 */
@Mapper
interface PositionReferenceMapper {

  boolean existsById(@Param("id") Long id);

  @Nullable String findNameById(@Param("id") Long id);

  List<PositionReference> findAll();
}
