package com.myroutine.water.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.myroutine.common.exception.ResourceNotFoundException;
import com.myroutine.user.entity.FitnessProfile;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;
import com.myroutine.water.dto.WaterDayResponse;
import com.myroutine.water.dto.WaterEntryRequest;
import com.myroutine.water.dto.WaterEntryResponse;
import com.myroutine.water.entity.WaterEntry;
import com.myroutine.water.enums.WaterUnit;
import com.myroutine.water.repository.WaterEntryRepository;

@Service
@Transactional
public class WaterTrackingService {
    private final WaterEntryRepository entryRepository;
    private final FitnessProfileRepository profileRepository;

    public WaterTrackingService(WaterEntryRepository entryRepository, FitnessProfileRepository profileRepository) {
        this.entryRepository = entryRepository;
        this.profileRepository = profileRepository;
    }

    public WaterEntry create(User user, WaterEntryRequest request) {
        WaterEntry entry = new WaterEntry(user);
        apply(entry, request);
        return entryRepository.save(entry);
    }

    public WaterEntry update(Long userId, Long id, WaterEntryRequest request) {
        WaterEntry entry = findOwned(userId, id);
        apply(entry, request);
        return entryRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public WaterDayResponse day(Long userId, LocalDate date) {
        FitnessProfile profile = profileRepository.findByUserId(userId).orElse(null);
        ZoneId zone = profile == null ? ZoneId.of("UTC") : ZoneId.of(profile.getTimeZone());
        var start = date.atStartOfDay(zone).toInstant();
        var end = date.plusDays(1).atStartOfDay(zone).toInstant();
        var entries = entryRepository.findByUserIdAndConsumedAtGreaterThanEqualAndConsumedAtLessThanOrderByConsumedAtAsc(
                userId, start, end);
        BigDecimal consumed = entries.stream().map(WaterEntry::getAmountMl)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal target = profile == null ? null : profile.getDailyWaterTargetMl();
        return new WaterDayResponse(date, entries.stream().map(WaterEntryResponse::from).toList(), consumed,
                target, target == null ? null : target.subtract(consumed));
    }

    public void delete(Long userId, Long id) { entryRepository.delete(findOwned(userId, id)); }

    private WaterEntry findOwned(Long userId, Long id) {
        return entryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Water entry not found"));
    }

    private void apply(WaterEntry e, WaterEntryRequest r) {
        BigDecimal ml = switch (r.unit()) {
            case ML -> r.amount();
            case LITER -> r.amount().multiply(BigDecimal.valueOf(1000));
            case FL_OZ -> r.amount().multiply(new BigDecimal("29.5735295625"));
        };
        e.setAmountMl(ml.setScale(2, RoundingMode.HALF_UP));
        e.setConsumedAt(r.consumedAt().toInstant());
    }
}
