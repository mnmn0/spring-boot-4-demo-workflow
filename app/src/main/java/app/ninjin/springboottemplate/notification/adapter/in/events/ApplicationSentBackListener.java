package app.ninjin.springboottemplate.notification.adapter.in.events;

import app.ninjin.springboottemplate.application.application.event.ApplicationSentBackEvent;
import app.ninjin.springboottemplate.notification.application.port.in.NotificationCommandUseCase;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationTypeDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/** 申請差し戻しイベントを受信して通知を生成するリスナー。 */
@Component
@RequiredArgsConstructor
class ApplicationSentBackListener {

  private final NotificationCommandUseCase notificationCommandUseCase;
  private final MessageSource messageSource;

  @ApplicationModuleListener
  void on(ApplicationSentBackEvent event) {
    String title =
        messageSource.getMessage(
            "notification.sentBack.title",
            new Object[] {event.applicationTitle()},
            java.util.Locale.JAPANESE);
    String message =
        messageSource.getMessage(
            "notification.sentBack.message",
            new Object[] {event.applicationTitle(), event.actorName()},
            java.util.Locale.JAPANESE);

    notificationCommandUseCase.create(
        event.recipientUserId(),
        NotificationTypeDto.SENT_BACK,
        event.applicationId(),
        title,
        message);
  }
}
