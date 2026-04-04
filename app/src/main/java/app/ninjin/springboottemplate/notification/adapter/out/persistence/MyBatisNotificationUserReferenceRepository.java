package app.ninjin.springboottemplate.notification.adapter.out.persistence;

import app.ninjin.springboottemplate.notification.application.port.out.NotificationUserReferenceRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** {@link NotificationUserReferenceRepository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatisNotificationUserReferenceRepository implements NotificationUserReferenceRepository {

  private final NotificationUserRefMapper mapper;

  @Override
  public Optional<Long> findUserIdByEmail(String email) {
    return Optional.ofNullable(mapper.findUserIdByEmail(email));
  }
}
