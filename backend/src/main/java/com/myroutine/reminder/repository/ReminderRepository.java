package com.myroutine.reminder.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myroutine.reminder.entity.Reminder;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    List<Reminder> findByUserIdOrderByNextFireAtAsc(Long userId);
    Optional<Reminder> findByIdAndUserId(Long id, Long userId);
    List<Reminder> findTop100ByEnabledTrueAndNextFireAtLessThanEqualOrderByNextFireAtAsc(Instant now);
    List<Reminder> findByUserIdAndEnabledTrueAndNextFireAtGreaterThanEqualAndNextFireAtLessThanOrderByNextFireAtAsc(
            Long userId, Instant start, Instant end);
}
