package com.myroutine.routine.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.myroutine.common.exception.ResourceNotFoundException;
import com.myroutine.routine.dto.DailyActivityRequest;
import com.myroutine.routine.dto.ProductivitySessionRequest;
import com.myroutine.routine.entity.DailyActivity;
import com.myroutine.routine.entity.ProductivitySession;
import com.myroutine.routine.repository.DailyActivityRepository;
import com.myroutine.routine.repository.ProductivitySessionRepository;
import com.myroutine.user.entity.User;

@Service
@Transactional
public class DailyActivityService {
    private final DailyActivityRepository activityRepository;
    private final ProductivitySessionRepository sessionRepository;

    public DailyActivityService(DailyActivityRepository activityRepository,
            ProductivitySessionRepository sessionRepository) {
        this.activityRepository = activityRepository;
        this.sessionRepository = sessionRepository;
    }

    public DailyActivity put(User user, LocalDate date, DailyActivityRequest request) {
        DailyActivity activity = activityRepository.findByUserIdAndActivityDate(user.getId(), date)
                .orElseGet(() -> new DailyActivity(user, date));
        activity.setWakeUpTime(request.wakeUpTime());
        activity.setBedtime(request.bedtime());
        activity.setNotes(request.notes());
        return activityRepository.save(activity);
    }

    @Transactional(readOnly = true)
    public DailyActivity get(Long userId, LocalDate date) {
        return activityRepository.findByUserIdAndActivityDate(userId, date)
                .orElseThrow(() -> new ResourceNotFoundException("Daily activity not found"));
    }

    @Transactional(readOnly = true)
    public List<DailyActivity> history(Long userId, LocalDate start, LocalDate end) {
        if (start.isAfter(end)) throw new IllegalArgumentException("startDate must be on or before endDate");
        return activityRepository.findByUserIdAndActivityDateBetweenOrderByActivityDateDesc(userId, start, end);
    }

    public ProductivitySession addProductivitySession(Long userId, LocalDate date,
            ProductivitySessionRequest request) {
        DailyActivity activity = get(userId, date);
        ProductivitySession session = new ProductivitySession(activity);
        apply(session, request);
        return sessionRepository.save(session);
    }

    public ProductivitySession updateProductivitySession(Long userId, Long id,
            ProductivitySessionRequest request) {
        ProductivitySession session = ownedSession(userId, id);
        apply(session, request);
        return sessionRepository.save(session);
    }

    public void deleteProductivitySession(Long userId, Long id) {
        sessionRepository.delete(ownedSession(userId, id));
    }

    private ProductivitySession ownedSession(Long userId, Long id) {
        return sessionRepository.findByIdAndDailyActivity_User_Id(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Productivity session not found"));
    }

    private void apply(ProductivitySession session, ProductivitySessionRequest request) {
        if (!request.endedAt().isAfter(request.startedAt())) {
            throw new IllegalArgumentException("endedAt must be after startedAt");
        }
        session.setStartedAt(request.startedAt().toInstant());
        session.setEndedAt(request.endedAt().toInstant());
        session.setDescription(request.description());
    }
}
