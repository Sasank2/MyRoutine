package com.myroutine.notification.service;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.myroutine.common.exception.ResourceNotFoundException;
import com.myroutine.notification.dto.*;
import com.myroutine.notification.entity.*;
import com.myroutine.notification.repository.*;
import com.myroutine.user.repository.*;
import com.myroutine.reminder.event.ReminderDueEvent;
@Service @Transactional
public class NotificationService {
 private final AppNotificationRepository notifications; private final NotificationPreferencesRepository preferences; private final UserRepository users; private final FitnessProfileRepository profiles;
 public NotificationService(AppNotificationRepository n,NotificationPreferencesRepository p,UserRepository u,FitnessProfileRepository f){notifications=n;preferences=p;users=u;profiles=f;}
 public void reminderDue(ReminderDueEvent event){String key="reminder:"+event.reminderId()+":"+event.scheduledAt();if(notifications.existsByDedupeKey(key)||preferences.findById(event.userId()).map(p->!p.isInAppEnabled()).orElse(false))return;users.findById(event.userId()).ifPresent(user->notifications.save(new AppNotification(user,event.category(),event.title(),event.message(),"REMINDER",event.reminderId(),key)));}
 @Transactional(readOnly=true) public Page<NotificationResponse> list(long userId,boolean unread,int page,int size){checkPage(page,size);return (unread?notifications.findByUserIdAndReadAtIsNullOrderByCreatedAtDesc(userId,PageRequest.of(page,size)):notifications.findByUserIdOrderByCreatedAtDesc(userId,PageRequest.of(page,size))).map(NotificationResponse::from);}
 public long unreadCount(long id){return notifications.countByUserIdAndReadAtIsNull(id);}
 public NotificationResponse markRead(long userId,long id){var n=notifications.findByIdAndUserId(id,userId).orElseThrow(()->new ResourceNotFoundException("Notification not found"));n.markRead();return NotificationResponse.from(n);}
 public void readAll(long id){notifications.markAllRead(id,Instant.now());}
 public void delete(long userId,long id){if(notifications.deleteByIdAndUserId(id,userId)==0)throw new ResourceNotFoundException("Notification not found");}
 public NotificationPreferencesResponse getPreferences(long userId,boolean smtp){var user=users.findById(userId).orElseThrow();var p=preferences.findByUserId(userId).orElseGet(()->preferences.save(new NotificationPreferences(user)));String zone=profiles.findByUserId(userId).map(x->x.getTimeZone()).orElse("UTC");return NotificationPreferencesResponse.from(p,zone,smtp);}
 public NotificationPreferencesResponse updatePreferences(long userId,NotificationPreferencesRequest r,boolean smtp){var user=users.findById(userId).orElseThrow();var p=preferences.findByUserId(userId).orElseGet(()->preferences.save(new NotificationPreferences(user)));p.update(r.inAppEnabled(),r.browserEnabled(),r.emailEnabled()&&smtp,r.workoutReminders(),r.mealReminders(),r.waterReminders(),r.weightReminders(),r.habitReminders(),r.quietHoursStart(),r.quietHoursEnd());String zone=profiles.findByUserId(userId).map(x->x.getTimeZone()).orElse("UTC");return NotificationPreferencesResponse.from(p,zone,smtp);}
 private void checkPage(int page,int size){if(page<0||size<1||size>100)throw new IllegalArgumentException("page must be >= 0 and size between 1 and 100");}
}
