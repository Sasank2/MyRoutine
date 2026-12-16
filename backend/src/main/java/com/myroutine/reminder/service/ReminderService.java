package com.myroutine.reminder.service;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.myroutine.common.exception.ResourceNotFoundException;
import com.myroutine.reminder.dto.ReminderRequest;
import com.myroutine.reminder.entity.Reminder;
import com.myroutine.reminder.enums.ReminderRecurrence;
import com.myroutine.reminder.event.ReminderDueEvent;
import com.myroutine.reminder.repository.ReminderRepository;
import com.myroutine.user.entity.FitnessProfile;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;

@Service
@Transactional
public class ReminderService {
    private final ReminderRepository reminderRepository;
    private final FitnessProfileRepository profileRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ReminderService(ReminderRepository reminderRepository, FitnessProfileRepository profileRepository,
            ApplicationEventPublisher eventPublisher) {
        this.reminderRepository = reminderRepository;
        this.profileRepository = profileRepository;
        this.eventPublisher = eventPublisher;
    }

    public Reminder create(User user, ReminderRequest request) {
        validate(request);
        Reminder reminder = new Reminder(user);
        apply(reminder, request, user.getId());
        if (reminder.isEnabled() && reminder.getNextFireAt() == null) {
            throw new IllegalArgumentException("The reminder schedule must be in the future");
        }
        return reminderRepository.save(reminder);
    }

    public Reminder update(Long userId, Long id, ReminderRequest request) {
        validate(request);
        Reminder reminder = findOwned(userId, id);
        apply(reminder, request, userId);
        if (reminder.isEnabled() && reminder.getNextFireAt() == null) {
            throw new IllegalArgumentException("The reminder schedule must be in the future");
        }
        return reminderRepository.save(reminder);
    }

    @Transactional(readOnly = true)
    public List<Reminder> list(Long userId) { return reminderRepository.findByUserIdOrderByNextFireAtAsc(userId); }

    public void delete(Long userId, Long id) { reminderRepository.delete(findOwned(userId, id)); }

    /** Polls due reminders; event consumers can deliver push notifications or email. */
    public void dispatchDue(Instant now) {
        for (Reminder reminder : reminderRepository
                .findTop100ByEnabledTrueAndNextFireAtLessThanEqualOrderByNextFireAtAsc(now)) {
            Instant scheduledAt = reminder.getNextFireAt();
            ReminderDueEvent dueEvent = new ReminderDueEvent(reminder.getId(), reminder.getUser().getId(),
                    reminder.getTitle(), reminder.getMessage(), reminder.getType().name(), reminder.getTimeZone(), scheduledAt);
            if (reminder.getRecurrence() == ReminderRecurrence.ONCE) {
                reminder.setEnabled(false);
                reminder.setNextFireAt(null);
            } else {
                reminder.setNextFireAt(nextFire(reminder, now));
            }
            reminderRepository.save(reminder);
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    eventPublisher.publishEvent(dueEvent);
                }
            });
        }
    }

    private Reminder findOwned(Long userId, Long id) {
        return reminderRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found"));
    }

    private void apply(Reminder r, ReminderRequest request, Long userId) {
        r.setTitle(request.title().trim());
        r.setMessage(request.message());
        r.setType(request.type());
        r.setRecurrence(request.recurrence());
        r.setLocalTime(request.localTime());
        r.setOneTimeDate(request.oneTimeDate());
        r.setWeekdays(request.recurrence() == ReminderRecurrence.WEEKLY
                ? Set.copyOf(request.weekdays()) : Set.of());
        FitnessProfile profile = profileRepository.findByUserId(userId).orElse(null);
        r.setTimeZone(profile == null ? "UTC" : profile.getTimeZone());
        r.setEnabled(request.enabled() == null || request.enabled());
        r.setNextFireAt(r.isEnabled() ? nextFire(r, Instant.now()) : null);
    }

    private void validate(ReminderRequest request) {
        if (request.recurrence() == ReminderRecurrence.ONCE && request.oneTimeDate() == null) {
            throw new IllegalArgumentException("oneTimeDate is required for a one-time reminder");
        }
        if (request.recurrence() == ReminderRecurrence.WEEKLY && request.weekdays().isEmpty()) {
            throw new IllegalArgumentException("Choose at least one weekday for a weekly reminder");
        }
    }

    private Instant nextFire(Reminder reminder, Instant after) {
        ZoneId zone = ZoneId.of(reminder.getTimeZone());
        ZonedDateTime localNow = after.atZone(zone);
        if (reminder.getRecurrence() == ReminderRecurrence.ONCE) {
            if (reminder.getOneTimeDate().isBefore(localNow.toLocalDate())) return null;
            Instant candidate = reminder.getOneTimeDate().atTime(reminder.getLocalTime()).atZone(zone).toInstant();
            return candidate.isAfter(after) ? candidate : null;
        }
        for (int offset = 0; offset <= 7; offset++) {
            LocalDate date = localNow.toLocalDate().plusDays(offset);
            if (reminder.getRecurrence() == ReminderRecurrence.WEEKLY
                    && !reminder.getWeekdays().contains(DayOfWeek.from(date))) continue;
            Instant candidate = date.atTime(reminder.getLocalTime()).atZone(zone).toInstant();
            if (candidate.isAfter(after)) return candidate;
        }
        return null;
    }
}
