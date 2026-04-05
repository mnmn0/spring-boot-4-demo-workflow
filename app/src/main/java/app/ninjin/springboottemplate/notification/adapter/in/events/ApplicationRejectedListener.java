package app.ninjin.springboottemplate.notification.adapter.in.events;

import app.ninjin.springboottemplate.application.application.event.ApplicationRejectedEvent;
import app.ninjin.springboottemplate.notification.application.port.in.NotificationCommandUseCase;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationTypeDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/** 申請却下イベントを受信して通知を生成するリスナー。 */
@Component
@RequiredArgsConstructor
class ApplicationRejectedListener {

  private final NotificationCommandUseCase notificationCommandUseCase;
  private final MessageSource messageSource;

  @ApplicationModuleListener
  void on(ApplicationRejectedEvent event) {
    String title =
        messageSource.getMessage(
            "notification.rejected.title",
            new Object[] {event.applicationTitle()},
            java.util.Locale.JAPANESE);
    String message =
        messageSource.getMessage(
            "notification.rejected.message",
            new Object[] {event.applicationTitle()},
            java.util.Locale.JAPANESE);

    notificationCommandUseCase.create(
        event.recipientUserId(),
        NotificationTypeDto.REJECTED,
        event.applicationId(),
        title,
        message);
  }
}
