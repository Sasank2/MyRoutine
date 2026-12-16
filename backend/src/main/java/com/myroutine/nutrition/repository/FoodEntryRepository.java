package com.myroutine.nutrition.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myroutine.nutrition.entity.FoodEntry;

public interface FoodEntryRepository extends JpaRepository<FoodEntry, Long> {
    List<FoodEntry> findTop100ByUserIdOrderByConsumedAtDesc(Long userId);
    List<FoodEntry> findByUserIdAndConsumedAtGreaterThanEqualAndConsumedAtLessThanOrderByConsumedAtAsc(
            Long userId, Instant start, Instant end);
    Optional<FoodEntry> findByIdAndUserId(Long id, Long userId);
}
