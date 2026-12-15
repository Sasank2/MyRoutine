package com.myroutine.user.service;

import java.time.ZoneId;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.myroutine.common.exception.ConflictException;
import com.myroutine.common.exception.ResourceNotFoundException;
import com.myroutine.user.dto.FitnessProfileRequest;
import com.myroutine.user.entity.FitnessProfile;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;

@Service
@Transactional
public class FitnessProfileService {
    private final FitnessProfileRepository profileRepository;

    public FitnessProfileService(FitnessProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public FitnessProfile create(Long userId, User user, FitnessProfileRequest request) {
        if (profileRepository.existsByUserId(userId)) {
            throw new ConflictException("Fitness profile already exists");
        }
        FitnessProfile profile = new FitnessProfile(user);
        apply(profile, request);
        return profileRepository.save(profile);
    }

    @Transactional(readOnly = true)
    public FitnessProfile get(Long userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Fitness profile not found"));
    }

    public FitnessProfile update(Long userId, FitnessProfileRequest request) {
        FitnessProfile profile = get(userId);
        apply(profile, request);
        return profileRepository.save(profile);
    }

    private void apply(FitnessProfile profile, FitnessProfileRequest request) {
        if (request.dateOfBirth() != null) profile.setDateOfBirth(request.dateOfBirth());
        if (request.gender() != null) profile.setGender(request.gender());
        if (request.heightCm() != null) profile.setHeightCm(request.heightCm());
        if (request.startingWeightKg() != null) profile.setStartingWeightKg(request.startingWeightKg());
        if (request.targetWeightKg() != null) profile.setTargetWeightKg(request.targetWeightKg());
        if (request.activityLevel() != null) profile.setActivityLevel(request.activityLevel());
        if (request.fitnessGoal() != null) profile.setFitnessGoal(request.fitnessGoal());
        if (request.dailyCalorieTarget() != null) profile.setDailyCalorieTarget(request.dailyCalorieTarget());
        if (request.dailyProteinTargetGrams() != null) profile.setDailyProteinTargetGrams(request.dailyProteinTargetGrams());
        if (request.dailyWaterTargetMl() != null) profile.setDailyWaterTargetMl(request.dailyWaterTargetMl());
        if (request.preferredWeightUnit() != null) profile.setPreferredWeightUnit(request.preferredWeightUnit());
        if (request.timeZone() != null) profile.setTimeZone(ZoneId.of(request.timeZone()).getId());
    }
}
