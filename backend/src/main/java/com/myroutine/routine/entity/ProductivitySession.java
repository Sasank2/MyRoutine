package com.myroutine.routine.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "productivity_sessions")
public class ProductivitySession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "daily_activity_id", nullable = false)
    private DailyActivity dailyActivity;
    @Column(nullable = false)
    private Instant startedAt;
    @Column(nullable = false)
    private Instant endedAt;
    @Column(length = 300)
    private String description;

    protected ProductivitySession() {}
    public ProductivitySession(DailyActivity activity) { dailyActivity = activity; }
    public Long getId() { return id; }
    public DailyActivity getDailyActivity() { return dailyActivity; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant value) { startedAt = value; }
    public Instant getEndedAt() { return endedAt; }
    public void setEndedAt(Instant value) { endedAt = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }
}
