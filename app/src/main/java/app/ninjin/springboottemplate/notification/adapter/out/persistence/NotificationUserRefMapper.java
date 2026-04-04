package app.ninjin.springboottemplate.notification.adapter.out.persistence;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** ユーザー参照用の MyBatis マッパー。 */
@Mapper
interface NotificationUserRefMapper {

  /** メールアドレスからユーザー ID を取得する（有効なユーザーのみ）。 */
  @Nullable Long findUserIdByEmail(@Param("email") String email);
}
