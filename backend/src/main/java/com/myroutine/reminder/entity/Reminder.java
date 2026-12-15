package com.myroutine.reminder.entity;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.myroutine.reminder.enums.ReminderRecurrence;
import com.myroutine.reminder.enums.ReminderType;
import com.myroutine.user.entity.User;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "reminders")
public class Reminder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(nullable = false, length = 100)
    private String title;
    @Column(length = 1000)
    private String message;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24)
    private ReminderType type;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 12)
    private ReminderRecurrence recurrence;
    @Column(nullable = false)
    private LocalTime localTime;
    private LocalDate oneTimeDate;
    @ElementCollection
    @CollectionTable(name = "reminder_weekdays", joinColumns = @JoinColumn(name = "reminder_id"))
    @Column(name = "day_of_week", length = 10)
    @Enumerated(EnumType.STRING)
    private Set<DayOfWeek> weekdays = new HashSet<>();
    @Column(nullable = false, length = 64)
    private String timeZone;
    @Column(nullable = false)
    private boolean enabled = true;
    private Instant nextFireAt;
    @Version
    private Long version;
    @CreationTimestamp @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @UpdateTimestamp @Column(nullable = false)
    private Instant updatedAt;

    protected Reminder() {}
    public Reminder(User user) { this.user = user; }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getTitle() { return title; }
    public void setTitle(String v) { title = v; }
    public String getMessage() { return message; }
    public void setMessage(String v) { message = v; }
    public ReminderType getType() { return type; }
    public void setType(ReminderType v) { type = v; }
    public ReminderRecurrence getRecurrence() { return recurrence; }
    public void setRecurrence(ReminderRecurrence v) { recurrence = v; }
    public LocalTime getLocalTime() { return localTime; }
    public void setLocalTime(LocalTime v) { localTime = v; }
    public LocalDate getOneTimeDate() { return oneTimeDate; }
    public void setOneTimeDate(LocalDate v) { oneTimeDate = v; }
    public Set<DayOfWeek> getWeekdays() { return weekdays; }
    public void setWeekdays(Set<DayOfWeek> v) { weekdays = v; }
    public String getTimeZone() { return timeZone; }
    public void setTimeZone(String v) { timeZone = v; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean v) { enabled = v; }
    public Instant getNextFireAt() { return nextFireAt; }
    public void setNextFireAt(Instant v) { nextFireAt = v; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
