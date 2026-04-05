package app.ninjin.springboottemplate.application.adapter.out.persistence;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** notifications テーブルの未読件数を参照する MyBatis マッパー。 */
@Mapper
interface NotificationCountMapper {

  long countUnreadByUserId(@Param("userId") Long userId);
}
