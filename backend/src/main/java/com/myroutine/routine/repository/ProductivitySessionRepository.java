package com.myroutine.routine.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myroutine.routine.entity.ProductivitySession;

public interface ProductivitySessionRepository extends JpaRepository<ProductivitySession, Long> {
    Optional<ProductivitySession> findByIdAndDailyActivity_User_Id(Long id, Long userId);
}
