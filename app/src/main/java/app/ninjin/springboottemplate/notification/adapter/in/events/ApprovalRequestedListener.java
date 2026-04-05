package app.ninjin.springboottemplate.notification.adapter.in.events;

import app.ninjin.springboottemplate.application.application.event.ApprovalRequestedEvent;
import app.ninjin.springboottemplate.notification.application.port.in.NotificationCommandUseCase;
import app.ninjin.springboottemplate.notification.application.port.in.dto.NotificationTypeDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/** 承認依頼イベントを受信して通知を生成するリスナー。 */
@Component
@RequiredArgsConstructor
class ApprovalRequestedListener {

  private final NotificationCommandUseCase notificationCommandUseCase;
  private final MessageSource messageSource;

  @ApplicationModuleListener
  void on(ApprovalRequestedEvent event) {
    String title =
        messageSource.getMessage(
            "notification.approvalRequest.title",
            new Object[] {event.applicationTitle()},
            java.util.Locale.JAPANESE);
    String message =
        messageSource.getMessage(
            "notification.approvalRequest.message",
            new Object[] {event.applicationTitle(), event.applicantName()},
            java.util.Locale.JAPANESE);

    for (Long recipientUserId : event.recipientUserIds()) {
      notificationCommandUseCase.create(
          recipientUserId,
          NotificationTypeDto.APPROVAL_REQUEST,
          event.applicationId(),
          title,
          message);
    }
  }
}
