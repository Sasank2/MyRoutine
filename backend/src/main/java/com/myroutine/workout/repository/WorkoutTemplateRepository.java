package com.myroutine.workout.repository;
import java.util.*;import org.springframework.data.jpa.repository.EntityGraph;import org.springframework.data.jpa.repository.JpaRepository;import com.myroutine.workout.entity.WorkoutTemplate;
public interface WorkoutTemplateRepository extends JpaRepository<WorkoutTemplate,Long>{@EntityGraph(attributePaths="exercises") List<WorkoutTemplate> findByUserIdOrderByNameAsc(Long userId);@EntityGraph(attributePaths="exercises") Optional<WorkoutTemplate> findByIdAndUserId(Long id,Long userId);}
