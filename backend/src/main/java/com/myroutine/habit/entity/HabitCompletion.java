package com.myroutine.habit.entity;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "habit_completions", uniqueConstraints = @UniqueConstraint(
        name = "uk_habit_completion_date", columnNames = {"habit_id", "completion_date"}))
public class HabitCompletion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "habit_id", nullable = false)
    private Habit habit;
    @Column(name = "completion_date", nullable = false)
    private LocalDate completionDate;
    @Column(nullable = false)
    private Instant completedAt;

    protected HabitCompletion() {}
    public HabitCompletion(Habit habit, LocalDate date) {
        this.habit = habit;
        this.completionDate = date;
        this.completedAt = Instant.now();
    }
    public Long getId() { return id; }
    public Habit getHabit() { return habit; }
    public LocalDate getCompletionDate() { return completionDate; }
    public Instant getCompletedAt() { return completedAt; }
}
