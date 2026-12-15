package com.myroutine.workout.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.myroutine.common.exception.ResourceNotFoundException;
import com.myroutine.user.entity.User;
import com.myroutine.workout.dto.ExerciseSetRequest;
import com.myroutine.workout.dto.WorkoutExerciseRequest;
import com.myroutine.workout.dto.WorkoutRequest;
import com.myroutine.workout.dto.WorkoutResponse;
import com.myroutine.workout.entity.ExerciseSet;
import com.myroutine.workout.entity.WorkoutExercise;
import com.myroutine.workout.entity.WorkoutSession;
import com.myroutine.workout.repository.WorkoutSessionRepository;

@Service
@Transactional
public class WorkoutService {
    private final WorkoutSessionRepository workoutRepository;

    public WorkoutService(WorkoutSessionRepository workoutRepository) { this.workoutRepository = workoutRepository; }

    public WorkoutSession create(User user, WorkoutRequest request) {
        WorkoutSession workout = new WorkoutSession(user);
        apply(workout, request);
        return workoutRepository.save(workout);
    }

    public WorkoutSession update(Long userId, Long id, WorkoutRequest request) {
        WorkoutSession workout = findOwned(userId, id);
        apply(workout, request);
        return workoutRepository.save(workout);
    }

    @Transactional(readOnly = true)
    public List<WorkoutSession> history(Long userId, java.time.LocalDate start, java.time.LocalDate end) {
        if (start.isAfter(end)) throw new IllegalArgumentException("startDate must be on or before endDate");
        return workoutRepository.findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDesc(userId, start, end);
    }

    @Transactional(readOnly = true)
    public Page<WorkoutResponse> historyPage(Long userId, java.time.LocalDate start,
            java.time.LocalDate end, Pageable pageable) {
        if (start.isAfter(end)) throw new IllegalArgumentException("startDate must be on or before endDate");
        return workoutRepository.findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDesc(userId, start, end, pageable)
                .map(WorkoutResponse::from);
    }

    @Transactional(readOnly = true)
    public List<ExerciseProgress> exerciseProgress(Long userId, String exerciseName) {
        return workoutRepository.findByUserIdOrderByWorkoutDateDesc(userId).stream()
                .flatMap(workout -> workout.getExercises().stream()
                        .filter(exercise -> exercise.getExerciseName().equalsIgnoreCase(exerciseName))
                        .map(exercise -> new ExerciseProgress(workout.getWorkoutDate(), exercise.getExerciseName(),
                                exercise.getSets().stream().map(set -> new ExerciseSetProgress(set.getRepetitions(),
                                        set.getWeightKg(), set.getRestDurationSeconds())).toList())))
                .toList();
    }

    public void delete(Long userId, Long id) { workoutRepository.delete(findOwned(userId, id)); }

    private WorkoutSession findOwned(Long userId, Long id) {
        return workoutRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Workout not found"));
    }

    private void apply(WorkoutSession workout, WorkoutRequest request) {
        if (request.startedAt() != null && request.endedAt() != null
                && !request.endedAt().isAfter(request.startedAt())) {
            throw new IllegalArgumentException("endedAt must be after startedAt");
        }
        workout.setWorkoutDate(request.workoutDate());
        workout.setStartedAt(request.startedAt() == null ? null : request.startedAt().toInstant());
        workout.setEndedAt(request.endedAt() == null ? null : request.endedAt().toInstant());
        workout.setNotes(request.notes());
        workout.setMuscleGroups(request.muscleGroups());
        List<WorkoutExercise> exercises = new ArrayList<>();
        for (WorkoutExerciseRequest exerciseRequest : request.exercises()) {
            WorkoutExercise exercise = new WorkoutExercise(exerciseRequest.exerciseName().trim());
            exercise.setNotes(exerciseRequest.notes());
            exercise.setCardioDurationSeconds(exerciseRequest.cardioDurationSeconds());
            exercise.setCardioDistanceMeters(exerciseRequest.cardioDistanceMeters());
            List<ExerciseSet> sets = new ArrayList<>();
            for (ExerciseSetRequest set : exerciseRequest.sets()) {
                sets.add(new ExerciseSet(set.repetitions(), set.weightKg(), set.restDurationSeconds()));
            }
            exercise.replaceSets(sets);
            exercises.add(exercise);
        }
        workout.replaceExercises(exercises);
    }

    public record ExerciseProgress(java.time.LocalDate workoutDate, String exerciseName,
            List<ExerciseSetProgress> sets) {}
    public record ExerciseSetProgress(Integer repetitions, java.math.BigDecimal weightKg, Integer restDurationSeconds) {}
}
