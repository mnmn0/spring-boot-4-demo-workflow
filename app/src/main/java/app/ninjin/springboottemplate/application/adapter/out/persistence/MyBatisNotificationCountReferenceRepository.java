package app.ninjin.springboottemplate.application.adapter.out.persistence;

import app.ninjin.springboottemplate.application.application.port.out.NotificationCountReferenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** {@link NotificationCountReferenceRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisNotificationCountReferenceRepository implements NotificationCountReferenceRepository {

  private final NotificationCountMapper mapper;

  @Override
  public long countUnreadByUserId(Long userId) {
    return mapper.countUnreadByUserId(userId);
  }
}
