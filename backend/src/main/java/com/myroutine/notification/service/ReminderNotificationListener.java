package com.myroutine.notification.service;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import com.myroutine.reminder.event.ReminderDueEvent;
@Component public class ReminderNotificationListener {
 private final NotificationService service;
 private final ReminderEmailService emailService;
 public ReminderNotificationListener(NotificationService service,ReminderEmailService emailService){this.service=service;this.emailService=emailService;}
 @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT) public void onDue(ReminderDueEvent event){service.reminderDue(event);emailService.deliver(event);}
}
