package com.myroutine.habit.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myroutine.habit.entity.HabitCompletion;

public interface HabitCompletionRepository extends JpaRepository<HabitCompletion, Long> {
    List<HabitCompletion> findByHabitIdAndCompletionDateBetweenOrderByCompletionDateAsc(
            Long habitId, LocalDate start, LocalDate end);
    Optional<HabitCompletion> findByHabitIdAndCompletionDate(Long habitId, LocalDate date);
    List<HabitCompletion> findByHabitIdOrderByCompletionDateAsc(Long habitId);
}
