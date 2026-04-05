package app.ninjin.springboottemplate.notification.adapter.in.events;

import app.ninjin.springboottemplate.application.application.event.ApplicationCirculatedEvent;
import app.ninjin.springboottemplate.notification.application.port.in.NotificationCommandUseCase;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationTypeDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/** 回覧確認イベントを受信して通知を生成するリスナー。 */
@Component
@RequiredArgsConstructor
class ApplicationCirculatedListener {

  private final NotificationCommandUseCase notificationCommandUseCase;
  private final MessageSource messageSource;

  @ApplicationModuleListener
  void on(ApplicationCirculatedEvent event) {
    String title =
        messageSource.getMessage(
            "notification.circulation.title",
            new Object[] {event.applicationTitle()},
            java.util.Locale.JAPANESE);
    String message =
        messageSource.getMessage(
            "notification.circulation.message",
            new Object[] {event.applicationTitle(), event.applicantName()},
            java.util.Locale.JAPANESE);

    for (Long recipientUserId : event.recipientUserIds()) {
      notificationCommandUseCase.create(
          recipientUserId, NotificationTypeDto.CIRCULATION, event.applicationId(), title, message);
    }
  }
}
