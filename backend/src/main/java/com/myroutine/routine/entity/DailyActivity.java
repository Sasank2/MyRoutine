package com.myroutine.routine.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.myroutine.user.entity.User;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "daily_activities", uniqueConstraints = @UniqueConstraint(
        name = "uk_daily_activity_user_date", columnNames = {"user_id", "activity_date"}))
public class DailyActivity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;
    private LocalTime wakeUpTime;
    private LocalTime bedtime;
    @Column(length = 4000)
    private String notes;
    @OneToMany(mappedBy = "dailyActivity", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("startedAt ASC")
    private List<ProductivitySession> productivitySessions = new ArrayList<>();
    @CreationTimestamp @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @UpdateTimestamp @Column(nullable = false)
    private Instant updatedAt;

    protected DailyActivity() {}
    public DailyActivity(User user, LocalDate date) { this.user = user; this.activityDate = date; }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public LocalDate getActivityDate() { return activityDate; }
    public LocalTime getWakeUpTime() { return wakeUpTime; }
    public void setWakeUpTime(LocalTime value) { wakeUpTime = value; }
    public LocalTime getBedtime() { return bedtime; }
    public void setBedtime(LocalTime value) { bedtime = value; }
    public String getNotes() { return notes; }
    public void setNotes(String value) { notes = value; }
    public List<ProductivitySession> getProductivitySessions() { return productivitySessions; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
