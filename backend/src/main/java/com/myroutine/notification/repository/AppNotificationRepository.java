package com.myroutine.notification.repository;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import com.myroutine.notification.entity.AppNotification;
public interface AppNotificationRepository extends JpaRepository<AppNotification,Long>{
    Page<AppNotification> findByUserIdAndReadAtIsNullOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Page<AppNotification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    long countByUserIdAndReadAtIsNull(Long userId);
    Optional<AppNotification> findByIdAndUserId(Long id, Long userId);
    boolean existsByDedupeKey(String dedupeKey);
    int deleteByIdAndUserId(Long id, Long userId);
    @Modifying @Query("update AppNotification n set n.readAt = :readAt where n.user.id = :userId and n.readAt is null")
    int markAllRead(Long userId, java.time.Instant readAt);
}
