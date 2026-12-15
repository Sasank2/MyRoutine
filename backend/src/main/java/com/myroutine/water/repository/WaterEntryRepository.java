package com.myroutine.water.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myroutine.water.entity.WaterEntry;

public interface WaterEntryRepository extends JpaRepository<WaterEntry, Long> {
    List<WaterEntry> findByUserIdAndConsumedAtGreaterThanEqualAndConsumedAtLessThanOrderByConsumedAtAsc(
            Long userId, Instant start, Instant end);
    Optional<WaterEntry> findByIdAndUserId(Long id, Long userId);
}
