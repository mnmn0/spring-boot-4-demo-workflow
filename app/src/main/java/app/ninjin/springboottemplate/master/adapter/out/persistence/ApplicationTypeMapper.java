package app.ninjin.springboottemplate.master.adapter.out.persistence;

import app.ninjin.springboottemplate.master.domain.ApplicationType;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** 申請種別テーブルに対する MyBatis マッパーインターフェース。 */
@Mapper
interface ApplicationTypeMapper {

  List<ApplicationType> findAll();

  List<ApplicationType> findAllEnabled();

  @Nullable ApplicationType findById(Long id);

  Long insert(@Param("name") String name, @Param("description") @Nullable String description);

  void update(
      @Param("id") Long id,
      @Param("name") String name,
      @Param("description") @Nullable String description);

  void updateEnabled(@Param("id") Long id, @Param("enabled") boolean enabled);
}
