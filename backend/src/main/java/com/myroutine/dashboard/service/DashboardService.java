package com.myroutine.dashboard.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.myroutine.dashboard.dto.DashboardResponse;
import com.myroutine.habit.repository.HabitCompletionRepository;
import com.myroutine.habit.repository.HabitRepository;
import com.myroutine.nutrition.service.NutritionService;
import com.myroutine.reminder.dto.ReminderResponse;
import com.myroutine.reminder.repository.ReminderRepository;
import com.myroutine.routine.dto.DailyActivityResponse;
import com.myroutine.routine.repository.DailyActivityRepository;
import com.myroutine.user.entity.FitnessProfile;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;
import com.myroutine.water.service.WaterTrackingService;
import com.myroutine.weight.repository.WeightEntryRepository;
import com.myroutine.workout.enums.MuscleGroup;
import com.myroutine.workout.repository.WorkoutSessionRepository;
import com.myroutine.workout.enums.WorkoutStatus;
import com.myroutine.notification.repository.AppNotificationRepository;
import com.myroutine.workout.dto.WorkoutResponse;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final FitnessProfileRepository profileRepository;
    private final WeightEntryRepository weightRepository;
    private final NutritionService nutritionService;
    private final WaterTrackingService waterService;
    private final WorkoutSessionRepository workoutRepository;
    private final HabitRepository habitRepository;
    private final HabitCompletionRepository completionRepository;
    private final DailyActivityRepository activityRepository;
    private final ReminderRepository reminderRepository;
    private final AppNotificationRepository notificationRepository;

    public DashboardService(FitnessProfileRepository profileRepository, WeightEntryRepository weightRepository,
            NutritionService nutritionService, WaterTrackingService waterService,
            WorkoutSessionRepository workoutRepository, HabitRepository habitRepository,
            HabitCompletionRepository completionRepository, DailyActivityRepository activityRepository,
            ReminderRepository reminderRepository,AppNotificationRepository notificationRepository) {
        this.profileRepository = profileRepository;
        this.weightRepository = weightRepository;
        this.nutritionService = nutritionService;
        this.waterService = waterService;
        this.workoutRepository = workoutRepository;
        this.habitRepository = habitRepository;
        this.completionRepository = completionRepository;
        this.activityRepository = activityRepository;
        this.reminderRepository = reminderRepository;
        this.notificationRepository=notificationRepository;
    }

    public DashboardResponse get(User user, LocalDate requestedDate) {
        FitnessProfile profile = profileRepository.findByUserId(user.getId()).orElse(null);
        ZoneId zone = profile == null ? ZoneId.of("UTC") : ZoneId.of(profile.getTimeZone());
        LocalDate date = requestedDate == null ? LocalDate.now(zone) : requestedDate;

        var nutrition = nutritionService.day(user.getId(), date);
        var water = waterService.day(user.getId(), date);
        var workouts = workoutRepository.findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDesc(
                user.getId(), date, date);
        List<WorkoutResponse> workoutResponses = workouts.stream().map(WorkoutResponse::from).toList();
        long workoutSeconds = workoutResponses.stream().map(WorkoutResponse::durationSeconds)
                .filter(java.util.Objects::nonNull).mapToLong(Long::longValue).sum();
        HashSet<MuscleGroup> groups = new HashSet<>();
        workouts.forEach(workout -> groups.addAll(workout.getMuscleGroups()));

        List<String> completedHabits = new ArrayList<>();
        List<String> pendingHabits = new ArrayList<>();
        List<DashboardResponse.HabitPoint> habitPoints=new ArrayList<>();
        habitRepository.findByUserIdAndActiveTrueOrderByNameAsc(user.getId()).forEach(habit -> {
            boolean scheduled = habit.isDailySchedule() || habit.getScheduledDays().contains(date.getDayOfWeek());
            if (scheduled) {
                var completion=completionRepository.findByHabitIdAndCompletionDate(habit.getId(), date);
                if (completion.isPresent()) {
                    completedHabits.add(habit.getName());
                } else {
                    pendingHabits.add(habit.getName());
                }
                habitPoints.add(new DashboardResponse.HabitPoint(habit.getId(),habit.getName(),true,completion.isPresent(),completion.map(com.myroutine.habit.entity.HabitCompletion::getId).orElse(null)));
            }
        });

        var daily = activityRepository.findByUserIdAndActivityDate(user.getId(), date)
                .map(DailyActivityResponse::from).orElse(null);
        var weight = weightRepository
                .findFirstByUserIdAndEntryDateLessThanEqualOrderByEntryDateDesc(user.getId(), date);
        var start = date.atStartOfDay(zone).toInstant();
        var end = date.plusDays(1).atStartOfDay(zone).toInstant();
        List<ReminderResponse> reminders = reminderRepository
                .findByUserIdAndEnabledTrueAndNextFireAtGreaterThanEqualAndNextFireAtLessThanOrderByNextFireAtAsc(
                        user.getId(), start, end).stream().map(ReminderResponse::from).toList();

        var weightPoint=weight.map(e->new DashboardResponse.WeightPoint(e.getId(),e.getEntryDate(),e.getWeightKg())).orElse(null);
        var activeWorkout=workoutRepository.findFirstByUserIdAndStatus(user.getId(),WorkoutStatus.IN_PROGRESS).map(w->new DashboardResponse.ActiveWorkout(w.getId(),w.getStartedAt(),Math.max(0,java.time.Duration.between(w.getStartedAt(),java.time.Instant.now()).toSeconds()))).orElse(null);
        return new DashboardResponse(date,
                daily == null ? null : daily.wakeUpTime(),
                daily == null ? null : daily.sleepDurationMinutes(),
                weight.map(entry -> entry.getWeightKg()).orElse(null),
                nutrition.caloriesConsumed(), nutrition.caloriesRemaining(),
                nutrition.proteinConsumedGrams(), nutrition.proteinRemainingGrams(),
                water.consumedMl(), water.remainingMl(), workouts.size(), workoutSeconds,
                Set.copyOf(groups), completedHabits, pendingHabits,
                daily == null ? BigDecimal.ZERO : daily.productivityHours(),
                daily == null ? null : daily.notes(), reminders,zone.getId(),profile==null?null:profile.getDailyCalorieTarget(),profile==null?null:profile.getDailyProteinTargetGrams(),profile==null?null:profile.getDailyWaterTargetMl(),weightPoint,List.copyOf(habitPoints),notificationRepository.countByUserIdAndReadAtIsNull(user.getId()),activeWorkout);
    }
}
