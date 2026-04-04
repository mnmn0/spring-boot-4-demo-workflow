package app.ninjin.springboottemplate.notification.adapter.out.persistence;

import app.ninjin.springboottemplate.notification.domain.Notification;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** 通知テーブルへの MyBatis マッパー。 */
@Mapper
interface NotificationMapper {

  /** 通知を挿入し、生成された ID を返す。 */
  Long insert(
      @Param("recipientUserId") Long recipientUserId,
      @Param("type") String type,
      @Param("applicationId") @Nullable Long applicationId,
      @Param("title") String title,
      @Param("message") String message);

  /** ID で通知を検索する。 */
  @Nullable Notification findById(@Param("id") Long id);

  /** ユーザーの通知一覧を取得する。 */
  List<Notification> findByRecipientUserId(
      @Param("userId") Long userId,
      @Param("unreadOnly") @Nullable Boolean unreadOnly,
      @Param("offset") int offset,
      @Param("limit") int limit);

  /** ユーザーの通知件数を取得する。 */
  long countByRecipientUserId(
      @Param("userId") Long userId, @Param("unreadOnly") @Nullable Boolean unreadOnly);

  /** 通知を既読にする。 */
  void markAsRead(@Param("id") Long id);

  /** ユーザーの全通知を既読にする。 */
  void markAllAsRead(@Param("userId") Long userId);
}
