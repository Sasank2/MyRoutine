package com.myroutine.workout.entity;

import java.math.BigDecimal;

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
@Table(name = "exercise_sets")
public class ExerciseSet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    private WorkoutExercise exercise;
    @Column(name = "set_order", nullable = false)
    private Integer displayOrder;
    private Integer repetitions;
    @Column(precision = 8, scale = 3)
    private BigDecimal weightKg;
    private Integer restDurationSeconds;

    protected ExerciseSet() {}
    public ExerciseSet(Integer repetitions, BigDecimal weightKg, Integer restDurationSeconds) {
        this.repetitions = repetitions;
        this.weightKg = weightKg;
        this.restDurationSeconds = restDurationSeconds;
    }
    public Long getId() { return id; }
    public WorkoutExercise getExercise() { return exercise; }
    public void setExercise(WorkoutExercise value) { exercise = value; }
    public void setDisplayOrder(Integer value) { displayOrder = value; }
    public Integer getRepetitions() { return repetitions; }
    public BigDecimal getWeightKg() { return weightKg; }
    public Integer getRestDurationSeconds() { return restDurationSeconds; }
}
