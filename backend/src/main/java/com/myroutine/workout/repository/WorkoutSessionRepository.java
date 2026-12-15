package com.myroutine.workout.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.myroutine.workout.entity.WorkoutSession;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {
    @EntityGraph(attributePaths = {"muscleGroups", "exercises", "exercises.sets"})
    List<WorkoutSession> findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDesc(
            Long userId, LocalDate start, LocalDate end);

    Page<WorkoutSession> findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDesc(
            Long userId, LocalDate start, LocalDate end, Pageable pageable);

    @EntityGraph(attributePaths = {"muscleGroups", "exercises", "exercises.sets"})
    Optional<WorkoutSession> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = {"muscleGroups", "exercises", "exercises.sets"})
    List<WorkoutSession> findByUserIdOrderByWorkoutDateDesc(Long userId);
}
