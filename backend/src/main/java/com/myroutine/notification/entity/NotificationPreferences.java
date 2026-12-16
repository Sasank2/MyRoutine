package com.myroutine.notification.entity;

import java.time.LocalTime;
import com.myroutine.user.entity.User;
import jakarta.persistence.*;

@Entity
@Table(name = "notification_preferences")
public class NotificationPreferences {
    @Id @Column(name="user_id") private Long userId;
    @OneToOne(fetch=FetchType.LAZY) @MapsId @JoinColumn(name="user_id") private User user;
    @Column(nullable=false) private boolean inAppEnabled=true;
    @Column(nullable=false) private boolean browserEnabled=true;
    @Column(nullable=false) private boolean emailEnabled=false;
    @Column(nullable=false) private boolean workoutReminders=true;
    @Column(nullable=false) private boolean mealReminders=true;
    @Column(nullable=false) private boolean waterReminders=true;
    @Column(nullable=false) private boolean weightReminders=true;
    @Column(nullable=false) private boolean habitReminders=true;
    private LocalTime quietHoursStart;
    private LocalTime quietHoursEnd;
    protected NotificationPreferences() {}
    public NotificationPreferences(User user){this.user=user;}
    public Long getUserId(){return userId;} public boolean isInAppEnabled(){return inAppEnabled;} public boolean isBrowserEnabled(){return browserEnabled;}
    public boolean isEmailEnabled(){return emailEnabled;} public boolean isWorkoutReminders(){return workoutReminders;} public boolean isMealReminders(){return mealReminders;}
    public boolean isWaterReminders(){return waterReminders;} public boolean isWeightReminders(){return weightReminders;} public boolean isHabitReminders(){return habitReminders;}
    public LocalTime getQuietHoursStart(){return quietHoursStart;} public LocalTime getQuietHoursEnd(){return quietHoursEnd;}
    public void update(boolean inApp, boolean browser, boolean email, boolean workout, boolean meal, boolean water, boolean weight, boolean habit, LocalTime start, LocalTime end){
        inAppEnabled=inApp; browserEnabled=browser; emailEnabled=email; workoutReminders=workout; mealReminders=meal; waterReminders=water; weightReminders=weight; habitReminders=habit; quietHoursStart=start; quietHoursEnd=end;
    }
}
