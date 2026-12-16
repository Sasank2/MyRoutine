package com.myroutine.workout.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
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
import com.myroutine.workout.enums.WorkoutStatus;
import com.myroutine.workout.dto.WorkoutStartRequest;
import com.myroutine.workout.dto.WorkoutProgressRequest;
import com.myroutine.workout.dto.WorkoutCompleteRequest;
import com.myroutine.workout.repository.WorkoutSessionRepository;
import com.myroutine.workout.repository.ExerciseCatalogRepository;

@Service
@Transactional
public class WorkoutService {
    private final WorkoutSessionRepository workoutRepository;
    private final ExerciseCatalogRepository exerciseCatalogRepository;

    @Autowired public WorkoutService(WorkoutSessionRepository workoutRepository,ExerciseCatalogRepository exerciseCatalogRepository) { this.workoutRepository = workoutRepository;this.exerciseCatalogRepository=exerciseCatalogRepository; }
    public WorkoutService(WorkoutSessionRepository workoutRepository) { this.workoutRepository = workoutRepository;this.exerciseCatalogRepository=null; }

    public WorkoutSession create(User user, WorkoutRequest request) {
        WorkoutSession workout = new WorkoutSession(user);
        apply(workout, request);
        workout.setStatus(WorkoutStatus.COMPLETED);
        return workoutRepository.save(workout);
    }

    public WorkoutSession update(Long userId, Long id, WorkoutRequest request) {
        WorkoutSession workout = findOwned(userId, id);
        if(workout.getStatus()!=WorkoutStatus.COMPLETED) throw new IllegalArgumentException("Only completed workouts can be edited as history");
        apply(workout, request);
        return workoutRepository.save(workout);
    }

    public WorkoutSession start(User user, WorkoutStartRequest request) {
        if(workoutRepository.findFirstByUserIdAndStatus(user.getId(),WorkoutStatus.IN_PROGRESS).isPresent())
            throw new com.myroutine.common.exception.ConflictException("You already have an active workout");
        WorkoutSession workout=new WorkoutSession(user);workout.setWorkoutDate(request.workoutDate());workout.setStartedAt(request.startedAt().toInstant());workout.setNotes("");workout.setStatus(WorkoutStatus.IN_PROGRESS);return workoutRepository.saveAndFlush(workout);
    }

    @Transactional(readOnly=true) public java.util.Optional<WorkoutSession> active(long userId){return workoutRepository.findFirstByUserIdAndStatus(userId,WorkoutStatus.IN_PROGRESS);}

    public WorkoutSession progress(long userId,long id,WorkoutProgressRequest r){WorkoutSession w=findOwned(userId,id);checkActiveVersion(w,r.version());w.setNotes(r.notes());w.setMuscleGroups(r.muscleGroups());replaceExercises(w,r.exercises());return workoutRepository.saveAndFlush(w);}

    public WorkoutSession complete(long userId,long id,WorkoutCompleteRequest r){WorkoutSession w=findOwned(userId,id);checkActiveVersion(w,r.version());if(!r.endedAt().toInstant().isAfter(w.getStartedAt()))throw new IllegalArgumentException("endedAt must be after startedAt");w.setEndedAt(r.endedAt().toInstant());w.setStatus(WorkoutStatus.COMPLETED);return workoutRepository.saveAndFlush(w);}

    public void cancel(long userId,long id){WorkoutSession w=findOwned(userId,id);if(w.getStatus()!=WorkoutStatus.IN_PROGRESS)throw new IllegalArgumentException("Only an active workout can be cancelled");w.setStatus(WorkoutStatus.CANCELLED);workoutRepository.save(w);}

    @Transactional(readOnly=true) public List<PersonalRecord> records(long uid,java.time.LocalDate start,java.time.LocalDate end){validateRange(start,end);java.util.Map<String,RecordAccumulator> map=new java.util.LinkedHashMap<>();for(WorkoutSession w:workoutRepository.findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDesc(uid,start,end)){if(w.getStatus()!=WorkoutStatus.COMPLETED)continue;for(WorkoutExercise e:w.getExercises()){String key=e.getExerciseCatalogId()==null?e.getExerciseName().toLowerCase(java.util.Locale.ROOT):"id-"+e.getExerciseCatalogId();var a=map.computeIfAbsent(key,k->new RecordAccumulator(e.getExerciseCatalogId(),e.getExerciseName()));java.math.BigDecimal sessionVolume=java.math.BigDecimal.ZERO;for(ExerciseSet set:e.getSets()){var weight=set.getWeightKg();var reps=set.getRepetitions();if(weight!=null){sessionVolume=sessionVolume.add(weight.multiply(java.math.BigDecimal.valueOf(reps==null?0:reps)));if(a.maxWeight==null||weight.compareTo(a.maxWeight)>0){a.maxWeight=weight;a.achievedOn=w.getWorkoutDate();}if(reps!=null){var oneRm=weight.multiply(java.math.BigDecimal.ONE.add(java.math.BigDecimal.valueOf(reps).divide(java.math.BigDecimal.valueOf(30),6,java.math.RoundingMode.HALF_UP)));if(a.maxOneRepMax==null||oneRm.compareTo(a.maxOneRepMax)>0){a.maxOneRepMax=oneRm;a.achievedOn=w.getWorkoutDate();}}}}if(a.maxVolume==null||sessionVolume.compareTo(a.maxVolume)>0){a.maxVolume=sessionVolume;a.achievedOn=w.getWorkoutDate();}}}return map.values().stream().map(RecordAccumulator::toRecord).toList();}

    @Transactional(readOnly=true) public VolumeResponse volume(long uid,java.time.LocalDate start,java.time.LocalDate end,String bucket,com.myroutine.workout.enums.MuscleGroup group){validateRange(start,end);if(!java.util.Set.of("DAY","WEEK","MONTH").contains(bucket))throw new IllegalArgumentException("bucket must be DAY, WEEK, or MONTH");java.util.Map<java.time.LocalDate,VolumeAccumulator> map=new java.util.TreeMap<>();for(WorkoutSession w:workoutRepository.findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDesc(uid,start,end)){if(w.getStatus()!=WorkoutStatus.COMPLETED||(group!=null&&!w.getMuscleGroups().contains(group)))continue;var b=switch(bucket){case "WEEK"->w.getWorkoutDate().with(java.time.DayOfWeek.MONDAY);case "MONTH"->w.getWorkoutDate().withDayOfMonth(1);default->w.getWorkoutDate();};var a=map.computeIfAbsent(b,k->new VolumeAccumulator());a.workouts++;for(WorkoutExercise e:w.getExercises())for(ExerciseSet set:e.getSets()){a.sets++;if(set.getWeightKg()!=null&&set.getRepetitions()!=null)a.volume=a.volume.add(set.getWeightKg().multiply(java.math.BigDecimal.valueOf(set.getRepetitions())));}}var series=map.entrySet().stream().map(e->new VolumePoint(e.getKey(),e.getValue().volume,e.getValue().sets,e.getValue().workouts)).toList();var totalVolume=series.stream().map(VolumePoint::volumeKg).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);int totalSets=series.stream().mapToInt(VolumePoint::setCount).sum(),totalWorkouts=series.stream().mapToInt(VolumePoint::workoutCount).sum();return new VolumeResponse(start,end,bucket,series,new VolumeSummary(totalVolume,totalSets,totalWorkouts));}

    @Transactional(readOnly=true) public List<PreviousPerformance> previousPerformance(long uid,long workoutId){WorkoutSession current=findOwned(uid,workoutId);if(current.getWorkoutDate()==null)return List.of();return workoutRepository.findByUserIdAndWorkoutDateBetweenOrderByWorkoutDateDesc(uid,current.getWorkoutDate().minusYears(5),current.getWorkoutDate().minusDays(1)).stream().filter(w->w.getStatus()==WorkoutStatus.COMPLETED).flatMap(w->w.getExercises().stream().filter(e->current.getExercises().stream().anyMatch(c->sameExercise(c,e))).map(e->new PreviousPerformance(w.getWorkoutDate(),e.getExerciseCatalogId(),e.getExerciseName(),e.getSets().stream().map(s->new ExerciseSetProgress(s.getRepetitions(),s.getWeightKg(),s.getRestDurationSeconds())).toList()))).toList();}
    private boolean sameExercise(WorkoutExercise a,WorkoutExercise b){return a.getExerciseCatalogId()!=null&&b.getExerciseCatalogId()!=null?a.getExerciseCatalogId().equals(b.getExerciseCatalogId()):a.getExerciseName().equalsIgnoreCase(b.getExerciseName());}
    private void validateRange(java.time.LocalDate start,java.time.LocalDate end){if(start==null||end==null||start.isAfter(end)||end.isAfter(start.plusYears(5)))throw new IllegalArgumentException("Invalid workout date range");}

    private void checkActiveVersion(WorkoutSession w,long version){if(w.getStatus()!=WorkoutStatus.IN_PROGRESS)throw new IllegalArgumentException("Workout is not active");if(!java.util.Objects.equals(w.getVersion(),version))throw new com.myroutine.common.exception.ConflictException("Workout changed since your last save. Reload the active workout.");}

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
        replaceExercises(workout,request.exercises());
    }

    private void replaceExercises(WorkoutSession workout,List<WorkoutExerciseRequest> exerciseRequests){
        List<WorkoutExercise> exercises = new ArrayList<>();
        for (WorkoutExerciseRequest exerciseRequest : exerciseRequests) {
            if(exerciseRequest.exerciseId()!=null&&exerciseCatalogRepository!=null){var catalog=exerciseCatalogRepository.findById(exerciseRequest.exerciseId()).filter(e->e.getOwner()==null||e.getOwner().getId().equals(workout.getUser().getId())).orElseThrow(()->new ResourceNotFoundException("Exercise not found"));}
            WorkoutExercise exercise = new WorkoutExercise(exerciseRequest.exerciseName().trim());
            exercise.setExerciseCatalogId(exerciseRequest.exerciseId());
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
    public record PersonalRecord(Long exerciseId,String exerciseName,java.math.BigDecimal maxWeightKg,java.math.BigDecimal maxEstimatedOneRepMaxKg,java.math.BigDecimal maxVolumeKg,java.time.LocalDate achievedOn){}
    private static class RecordAccumulator{Long id;String name;java.math.BigDecimal maxWeight,maxOneRepMax,maxVolume;java.time.LocalDate achievedOn;RecordAccumulator(Long id,String name){this.id=id;this.name=name;}PersonalRecord toRecord(){return new PersonalRecord(id,name,maxWeight,maxOneRepMax,maxVolume,achievedOn);}}
    private static class VolumeAccumulator{java.math.BigDecimal volume=java.math.BigDecimal.ZERO;int sets,workouts;}
    public record VolumePoint(java.time.LocalDate periodStart,java.math.BigDecimal volumeKg,int setCount,int workoutCount){}
    public record VolumeSummary(java.math.BigDecimal totalVolumeKg,int totalSets,int totalWorkouts){}
    public record VolumeResponse(java.time.LocalDate startDate,java.time.LocalDate endDate,String bucket,List<VolumePoint> series,VolumeSummary summary){}
    public record PreviousPerformance(java.time.LocalDate workoutDate,Long exerciseId,String exerciseName,List<ExerciseSetProgress> sets){}
}
