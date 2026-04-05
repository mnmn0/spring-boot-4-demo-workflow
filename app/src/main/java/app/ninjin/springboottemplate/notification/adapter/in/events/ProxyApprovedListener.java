package app.ninjin.springboottemplate.notification.adapter.in.events;

import app.ninjin.springboottemplate.application.application.event.ProxyApprovedEvent;
import app.ninjin.springboottemplate.notification.application.port.in.NotificationCommandUseCase;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationTypeDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/** 代理承認イベントを受信して通知を生成するリスナー。 */
@Component
@RequiredArgsConstructor
class ProxyApprovedListener {

  private final NotificationCommandUseCase notificationCommandUseCase;
  private final MessageSource messageSource;

  @ApplicationModuleListener
  void on(ProxyApprovedEvent event) {
    String title =
        messageSource.getMessage(
            "notification.proxyApproved.title",
            new Object[] {event.applicationTitle()},
            java.util.Locale.JAPANESE);
    String message =
        messageSource.getMessage(
            "notification.proxyApproved.message",
            new Object[] {event.applicationTitle(), event.proxyUserName()},
            java.util.Locale.JAPANESE);

    notificationCommandUseCase.create(
        event.recipientUserId(),
        NotificationTypeDto.PROXY_APPROVED,
        event.applicationId(),
        title,
        message);
  }
}
