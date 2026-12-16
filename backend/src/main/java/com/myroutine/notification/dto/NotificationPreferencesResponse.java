package com.myroutine.notification.dto;
import java.time.LocalTime;
import com.myroutine.notification.entity.NotificationPreferences;
public record NotificationPreferencesResponse(boolean inAppEnabled,boolean browserEnabled,boolean emailEnabled,boolean workoutReminders,boolean mealReminders,boolean waterReminders,boolean weightReminders,boolean habitReminders,LocalTime quietHoursStart,LocalTime quietHoursEnd,String timeZone,Capabilities capabilities){
 public record Capabilities(boolean inApp,boolean browser,boolean email){}
 public static NotificationPreferencesResponse from(NotificationPreferences p,String zone,boolean smtp){return new NotificationPreferencesResponse(p.isInAppEnabled(),p.isBrowserEnabled(),p.isEmailEnabled(),p.isWorkoutReminders(),p.isMealReminders(),p.isWaterReminders(),p.isWeightReminders(),p.isHabitReminders(),p.getQuietHoursStart(),p.getQuietHoursEnd(),zone,new Capabilities(true,true,smtp));}
}
