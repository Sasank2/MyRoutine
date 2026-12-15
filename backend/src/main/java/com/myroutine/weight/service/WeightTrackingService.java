package com.myroutine.weight.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.myroutine.common.exception.ConflictException;
import com.myroutine.common.exception.ResourceNotFoundException;
import com.myroutine.user.entity.FitnessProfile;
import com.myroutine.user.entity.User;
import com.myroutine.user.enums.MeasurementUnit;
import com.myroutine.user.repository.FitnessProfileRepository;
import com.myroutine.weight.dto.WeightEntryRequest;
import com.myroutine.weight.dto.WeightSummaryResponse;
import com.myroutine.weight.entity.WeightEntry;
import com.myroutine.weight.repository.WeightEntryRepository;

@Service
@Transactional
public class WeightTrackingService {
    private static final BigDecimal POUNDS_TO_KG = new BigDecimal("0.45359237");

    private final WeightEntryRepository entryRepository;
    private final FitnessProfileRepository profileRepository;

    public WeightTrackingService(WeightEntryRepository entryRepository, FitnessProfileRepository profileRepository) {
        this.entryRepository = entryRepository;
        this.profileRepository = profileRepository;
    }

    public WeightEntry create(User user, WeightEntryRequest request) {
        if (entryRepository.existsByUserIdAndEntryDate(user.getId(), request.date())) {
            throw new ConflictException("A weight entry already exists for this date");
        }
        return entryRepository.save(new WeightEntry(user, request.date(), toKg(request.weight(), request.unit())));
    }

    public WeightEntry update(Long userId, Long id, WeightEntryRequest request) {
        WeightEntry entry = findOwned(userId, id);
        if (!entry.getEntryDate().equals(request.date())
                && entryRepository.existsByUserIdAndEntryDateAndIdNot(userId, request.date(), id)) {
            throw new ConflictException("A weight entry already exists for this date");
        }
        entry.setEntryDate(request.date());
        entry.setWeightKg(toKg(request.weight(), request.unit()));
        return entryRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<WeightEntry> history(Long userId, LocalDate start, LocalDate end) {
        if (start.isAfter(end)) throw new IllegalArgumentException("startDate must be on or before endDate");
        return entryRepository.findByUserIdAndEntryDateBetweenOrderByEntryDateAsc(userId, start, end);
    }

    @Transactional(readOnly = true)
    public Page<WeightEntry> historyPage(Long userId, LocalDate start, LocalDate end, Pageable pageable) {
        if (start.isAfter(end)) throw new IllegalArgumentException("startDate must be on or before endDate");
        return entryRepository.findByUserIdAndEntryDateBetweenOrderByEntryDateAsc(userId, start, end, pageable);
    }

    @Transactional(readOnly = true)
    public WeightSummaryResponse summary(Long userId, LocalDate asOf) {
        var latest = entryRepository.findFirstByUserIdAndEntryDateLessThanEqualOrderByEntryDateDesc(userId, asOf);
        if (latest.isEmpty()) return new WeightSummaryResponse(null, null, null, null, null, null);

        LocalDate end = asOf;
        List<WeightEntry> week = history(userId, end.minusDays(6), end);
        List<WeightEntry> month = history(userId, end.minusDays(29), end);
        var first = entryRepository.findFirstByUserIdOrderByEntryDateAsc(userId);
        BigDecimal change = first.isEmpty() ? null : latest.get().getWeightKg()
                .subtract(first.get().getWeightKg()).setScale(3, RoundingMode.HALF_UP);

        FitnessProfile profile = profileRepository.findByUserId(userId).orElse(null);
        BigDecimal target = profile == null ? null : profile.getTargetWeightKg();
        BigDecimal remaining = target == null ? null : target.subtract(latest.get().getWeightKg())
                .setScale(3, RoundingMode.HALF_UP);
        return new WeightSummaryResponse(latest.get().getWeightKg(), change, average(week), average(month),
                target, remaining);
    }

    public void delete(Long userId, Long id) {
        entryRepository.delete(findOwned(userId, id));
    }

    private WeightEntry findOwned(Long userId, Long id) {
        return entryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Weight entry not found"));
    }

    private BigDecimal average(List<WeightEntry> entries) {
        if (entries.isEmpty()) return null;
        return entries.stream().map(WeightEntry::getWeightKg).reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(entries.size()), 3, RoundingMode.HALF_UP);
    }

    private BigDecimal toKg(BigDecimal value, MeasurementUnit unit) {
        return (unit == MeasurementUnit.LB ? value.multiply(POUNDS_TO_KG) : value)
                .setScale(3, RoundingMode.HALF_UP);
    }
}
