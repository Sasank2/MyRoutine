package com.myroutine.workout.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.myroutine.workout.entity.WorkoutSession;
import com.myroutine.workout.enums.WorkoutStatus;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {
    @EntityGraph(attributePaths = {"muscleGroups", "exercises"})
    Optional<WorkoutSession> findFirstByUserIdAndStatus(Long userId, WorkoutStatus status);
    @EntityGraph(attributePaths = {"muscleGroups", "exercises"})
    List<WorkoutSession> findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDesc(
            Long userId, LocalDate start, LocalDate end);

    Page<WorkoutSession> findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDesc(
            Long userId, LocalDate start, LocalDate end, Pageable pageable);

    @EntityGraph(attributePaths = {"muscleGroups", "exercises"})
    Optional<WorkoutSession> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = {"muscleGroups", "exercises"})
    List<WorkoutSession> findByUserIdOrderByWorkoutDateDesc(Long userId);
}
