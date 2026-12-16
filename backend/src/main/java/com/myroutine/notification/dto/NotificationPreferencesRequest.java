package com.myroutine.notification.dto;
import java.time.LocalTime;
import jakarta.validation.constraints.AssertTrue;
public record NotificationPreferencesRequest(boolean inAppEnabled,boolean browserEnabled,boolean emailEnabled,boolean workoutReminders,boolean mealReminders,boolean waterReminders,boolean weightReminders,boolean habitReminders,LocalTime quietHoursStart,LocalTime quietHoursEnd){
 @AssertTrue(message="Quiet hours start and end must both be set") public boolean isQuietHoursPairValid(){return (quietHoursStart==null)==(quietHoursEnd==null);}
}
