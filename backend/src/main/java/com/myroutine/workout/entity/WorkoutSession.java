package com.myroutine.workout.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.myroutine.user.entity.User;
import com.myroutine.workout.enums.MuscleGroup;
import com.myroutine.workout.enums.WorkoutStatus;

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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "workout_sessions")
public class WorkoutSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(nullable = false)
    private LocalDate workoutDate;
    private Instant startedAt;
    private Instant endedAt;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=16)
    private WorkoutStatus status = WorkoutStatus.COMPLETED;
    @Version private Long version;
    @Column(length = 1000)
    private String notes;
    @ElementCollection
    @CollectionTable(name = "workout_muscle_groups", joinColumns = @JoinColumn(name = "workout_id"))
    @Column(name = "muscle_group", nullable = false, length = 24)
    @Enumerated(EnumType.STRING)
    private Set<MuscleGroup> muscleGroups = new HashSet<>();
    @OneToMany(mappedBy = "workout", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    private List<WorkoutExercise> exercises = new ArrayList<>();
    @CreationTimestamp @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @UpdateTimestamp @Column(nullable = false)
    private Instant updatedAt;

    protected WorkoutSession() {}
    public WorkoutSession(User user) { this.user = user; }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public LocalDate getWorkoutDate() { return workoutDate; }
    public void setWorkoutDate(LocalDate value) { workoutDate = value; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant value) { startedAt = value; }
    public Instant getEndedAt() { return endedAt; }
    public void setEndedAt(Instant value) { endedAt = value; }
    public WorkoutStatus getStatus(){return status;}
    public void setStatus(WorkoutStatus value){status=value;}
    public Long getVersion(){return version;}
    public String getNotes() { return notes; }
    public void setNotes(String value) { notes = value; }
    public Set<MuscleGroup> getMuscleGroups() { return muscleGroups; }
    public void setMuscleGroups(Set<MuscleGroup> value) { muscleGroups = value; }
    public List<WorkoutExercise> getExercises() { return exercises; }
    public void replaceExercises(List<WorkoutExercise> value) {
        exercises.clear();
        for (int index = 0; index < value.size(); index++) {
            WorkoutExercise exercise = value.get(index);
            exercise.setWorkout(this);
            exercise.setDisplayOrder(index);
            exercises.add(exercise);
        }
    }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
