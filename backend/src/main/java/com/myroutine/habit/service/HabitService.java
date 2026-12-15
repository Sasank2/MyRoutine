package com.myroutine.habit.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.myroutine.common.exception.ConflictException;
import com.myroutine.common.exception.ResourceNotFoundException;
import com.myroutine.habit.dto.HabitHistoryResponse;
import com.myroutine.habit.dto.HabitRequest;
import com.myroutine.habit.entity.Habit;
import com.myroutine.habit.entity.HabitCompletion;
import com.myroutine.habit.repository.HabitCompletionRepository;
import com.myroutine.habit.repository.HabitRepository;
import com.myroutine.user.entity.FitnessProfile;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;

@Service
@Transactional
public class HabitService {
    private final HabitRepository habitRepository;
    private final HabitCompletionRepository completionRepository;
    private final FitnessProfileRepository profileRepository;

    public HabitService(HabitRepository habitRepository, HabitCompletionRepository completionRepository,
            FitnessProfileRepository profileRepository) {
        this.habitRepository = habitRepository;
        this.completionRepository = completionRepository;
        this.profileRepository = profileRepository;
    }

    public Habit create(User user, HabitRequest request) {
        validateSchedule(request);
        Habit habit = new Habit(user);
        apply(habit, request);
        return habitRepository.save(habit);
    }

    public Habit update(Long userId, Long id, HabitRequest request) {
        validateSchedule(request);
        Habit habit = findOwned(userId, id);
        apply(habit, request);
        return habitRepository.save(habit);
    }

    @Transactional(readOnly = true)
    public List<Habit> list(Long userId) { return habitRepository.findByUserIdAndActiveTrueOrderByNameAsc(userId); }

    public HabitCompletion complete(Long userId, Long habitId, LocalDate date) {
        Habit habit = findOwned(userId, habitId);
        if (date.isAfter(today(userId))) throw new IllegalArgumentException("A future habit date cannot be completed");
        if (!isScheduled(habit, date)) throw new IllegalArgumentException("This habit is not scheduled for that date");
        if (completionRepository.findByHabitIdAndCompletionDate(habitId, date).isPresent()) {
            throw new ConflictException("Habit is already completed for this date");
        }
        return completionRepository.save(new HabitCompletion(habit, date));
    }

    public void uncomplete(Long userId, Long habitId, LocalDate date) {
        findOwned(userId, habitId);
        HabitCompletion completion = completionRepository.findByHabitIdAndCompletionDate(habitId, date)
                .orElseThrow(() -> new ResourceNotFoundException("Habit completion not found"));
        completionRepository.delete(completion);
    }

    @Transactional(readOnly = true)
    public HabitHistoryResponse history(Long userId, Long habitId, LocalDate start, LocalDate end) {
        Habit habit = findOwned(userId, habitId);
        if (start.isAfter(end)) throw new IllegalArgumentException("startDate must be on or before endDate");
        List<LocalDate> completed = completionRepository
                .findByHabitIdAndCompletionDateBetweenOrderByCompletionDateAsc(habitId, start, end).stream()
                .map(HabitCompletion::getCompletionDate).toList();
        List<LocalDate> allCompletions = completionRepository.findByHabitIdOrderByCompletionDateAsc(habitId).stream()
                .map(HabitCompletion::getCompletionDate).toList();
        Set<LocalDate> completedSet = allCompletions.stream().collect(Collectors.toSet());
        int scheduled = 0;
        int completedScheduled = 0;
        int streak = 0;
        int longest = 0;
        int activeStreak = 0;
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            if (isScheduled(habit, date)) {
                scheduled++;
                if (completedSet.contains(date)) {
                    completedScheduled++;
                    activeStreak++;
                    longest = Math.max(longest, activeStreak);
                } else {
                    activeStreak = 0;
                }
            }
        }
        LocalDate today = today(userId);
        if (!allCompletions.isEmpty()) {
            int historicalStreak = 0;
            for (LocalDate date = allCompletions.getFirst(); !date.isAfter(today); date = date.plusDays(1)) {
                if (isScheduled(habit, date)) {
                    if (completedSet.contains(date)) {
                        historicalStreak++;
                        longest = Math.max(longest, historicalStreak);
                    } else {
                        historicalStreak = 0;
                    }
                }
            }
        }
        LocalDate cursor = today;
        if (isScheduled(habit, cursor) && !completedSet.contains(cursor)) cursor = cursor.minusDays(1);
        while (!allCompletions.isEmpty() && !cursor.isBefore(allCompletions.getFirst())) {
            if (isScheduled(habit, cursor)) {
                if (!completedSet.contains(cursor)) break;
                streak++;
            }
            cursor = cursor.minusDays(1);
        }
        double percentage = scheduled == 0 ? 0 : completedScheduled * 100.0 / scheduled;
        return new HabitHistoryResponse(habitId, start, end, completed, streak, longest, percentage);
    }

    public void delete(Long userId, Long habitId) { habitRepository.delete(findOwned(userId, habitId)); }

    private Habit findOwned(Long userId, Long habitId) {
        return habitRepository.findByIdAndUserId(habitId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Habit not found"));
    }

    private LocalDate today(Long userId) {
        FitnessProfile profile = profileRepository.findByUserId(userId).orElse(null);
        ZoneId zone = profile == null ? ZoneId.of("UTC") : ZoneId.of(profile.getTimeZone());
        return LocalDate.now(zone);
    }

    private boolean isScheduled(Habit habit, LocalDate date) {
        return habit.isDailySchedule() || habit.getScheduledDays().contains(date.getDayOfWeek());
    }

    private void validateSchedule(HabitRequest request) {
        if (!request.dailySchedule() && request.scheduledDays().isEmpty()) {
            throw new IllegalArgumentException("Choose at least one scheduled day for a selected-day habit");
        }
    }

    private void apply(Habit habit, HabitRequest request) {
        habit.setName(request.name().trim());
        habit.setDescription(request.description());
        habit.setDailySchedule(request.dailySchedule());
        habit.setScheduledDays(request.dailySchedule() ? Set.of() : Set.copyOf(request.scheduledDays()));
        if (request.active() != null) habit.setActive(request.active());
    }
}
