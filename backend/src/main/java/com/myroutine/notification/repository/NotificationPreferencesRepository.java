package com.myroutine.notification.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.myroutine.notification.entity.NotificationPreferences;
public interface NotificationPreferencesRepository extends JpaRepository<NotificationPreferences,Long>{ Optional<NotificationPreferences> findByUserId(Long userId); }
