package com.myroutine.habit.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myroutine.habit.entity.Habit;

public interface HabitRepository extends JpaRepository<Habit, Long> {
    List<Habit> findByUserIdAndActiveTrueOrderByNameAsc(Long userId);
    Optional<Habit> findByIdAndUserId(Long id, Long userId);
}
