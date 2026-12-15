package com.myroutine.weight.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.myroutine.weight.entity.WeightEntry;

public interface WeightEntryRepository extends JpaRepository<WeightEntry, Long> {
    List<WeightEntry> findByUserIdAndEntryDateBetweenOrderByEntryDateAsc(Long userId, LocalDate start, LocalDate end);
    Page<WeightEntry> findByUserIdAndEntryDateBetweenOrderByEntryDateAsc(
            Long userId, LocalDate start, LocalDate end, Pageable pageable);
    Optional<WeightEntry> findByIdAndUserId(Long id, Long userId);
    Optional<WeightEntry> findFirstByUserIdOrderByEntryDateDesc(Long userId);
    Optional<WeightEntry> findFirstByUserIdAndEntryDateLessThanEqualOrderByEntryDateDesc(Long userId, LocalDate date);
    Optional<WeightEntry> findFirstByUserIdOrderByEntryDateAsc(Long userId);
    boolean existsByUserIdAndEntryDateAndIdNot(Long userId, LocalDate date, Long id);
    boolean existsByUserIdAndEntryDate(Long userId, LocalDate date);
}
