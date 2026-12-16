package com.myroutine.workout.entity;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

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

@Entity
@Table(name = "workout_exercises")
public class WorkoutExercise {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_id", nullable = false)
    private WorkoutSession workout;
    @Column(nullable = false, length = 120)
    private String exerciseName;
    @Column(name="exercise_catalog_id")
    private Long exerciseCatalogId;
    @Column(name = "exercise_order", nullable = false)
    private Integer displayOrder;
    @Column(length = 2000)
    private String notes;
    private Integer cardioDurationSeconds;
    private java.math.BigDecimal cardioDistanceMeters;
    @OneToMany(mappedBy = "exercise", cascade = CascadeType.ALL, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    @OrderBy("displayOrder ASC")
    private List<ExerciseSet> sets = new ArrayList<>();

    protected WorkoutExercise() {}
    public WorkoutExercise(String exerciseName) { this.exerciseName = exerciseName; }
    public Long getId() { return id; }
    public WorkoutSession getWorkout() { return workout; }
    public void setWorkout(WorkoutSession value) { workout = value; }
    public void setDisplayOrder(Integer value) { displayOrder = value; }
    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String value) { exerciseName = value; }
    public Long getExerciseCatalogId(){return exerciseCatalogId;}
    public void setExerciseCatalogId(Long value){exerciseCatalogId=value;}
    public String getNotes() { return notes; }
    public void setNotes(String value) { notes = value; }
    public Integer getCardioDurationSeconds() { return cardioDurationSeconds; }
    public void setCardioDurationSeconds(Integer value) { cardioDurationSeconds = value; }
    public java.math.BigDecimal getCardioDistanceMeters() { return cardioDistanceMeters; }
    public void setCardioDistanceMeters(java.math.BigDecimal value) { cardioDistanceMeters = value; }
    public List<ExerciseSet> getSets() { return sets; }
    public void replaceSets(List<ExerciseSet> values) {
        sets.clear();
        for (int index = 0; index < values.size(); index++) {
            ExerciseSet set = values.get(index);
            set.setExercise(this);
            set.setDisplayOrder(index);
            sets.add(set);
        }
    }
}
