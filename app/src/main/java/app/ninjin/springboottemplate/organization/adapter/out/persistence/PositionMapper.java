package app.ninjin.springboottemplate.organization.adapter.out.persistence;

import app.ninjin.springboottemplate.organization.domain.Position;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** 役職テーブルに対する MyBatis マッパーインターフェース。 */
@Mapper
interface PositionMapper {

  List<Position> findAll();

  @Nullable Position findById(Long id);

  Long insert(@Param("name") String name, @Param("level") int level);

  void update(@Param("id") Long id, @Param("name") String name, @Param("level") int level);

  void delete(Long id);
}
