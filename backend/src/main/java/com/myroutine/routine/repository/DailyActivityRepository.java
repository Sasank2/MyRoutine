package com.myroutine.routine.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.myroutine.routine.entity.DailyActivity;

public interface DailyActivityRepository extends JpaRepository<DailyActivity, Long> {
    @EntityGraph(attributePaths = "productivitySessions")
    Optional<DailyActivity> findByUserIdAndActivityDate(Long userId, LocalDate date);
    @EntityGraph(attributePaths = "productivitySessions")
    List<DailyActivity> findByUserIdAndActivityDateBetweenOrderByActivityDateDesc(Long userId,
            LocalDate start, LocalDate end);
}
