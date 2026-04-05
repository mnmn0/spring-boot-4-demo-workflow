package app.ninjin.springboottemplate.notification.adapter.in.events;

import app.ninjin.springboottemplate.application.application.event.ApplicationApprovedEvent;
import app.ninjin.springboottemplate.notification.application.port.in.NotificationCommandUseCase;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationTypeDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/** 申請承認完了イベントを受信して通知を生成するリスナー。 */
@Component
@RequiredArgsConstructor
class ApplicationApprovedListener {

  private final NotificationCommandUseCase notificationCommandUseCase;
  private final MessageSource messageSource;

  @ApplicationModuleListener
  void on(ApplicationApprovedEvent event) {
    String title =
        messageSource.getMessage(
            "notification.approved.title",
            new Object[] {event.applicationTitle()},
            java.util.Locale.JAPANESE);
    String message =
        messageSource.getMessage(
            "notification.approved.message",
            new Object[] {event.applicationTitle()},
            java.util.Locale.JAPANESE);

    notificationCommandUseCase.create(
        event.recipientUserId(),
        NotificationTypeDto.APPROVED,
        event.applicationId(),
        title,
        message);
  }
}
