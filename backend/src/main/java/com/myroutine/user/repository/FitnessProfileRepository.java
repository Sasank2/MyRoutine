package com.myroutine.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myroutine.user.entity.FitnessProfile;

public interface FitnessProfileRepository extends JpaRepository<FitnessProfile, Long> {
    Optional<FitnessProfile> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
}
