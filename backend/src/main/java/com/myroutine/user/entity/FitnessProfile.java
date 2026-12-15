package com.myroutine.user.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.myroutine.user.enums.ActivityLevel;
import com.myroutine.user.enums.FitnessGoal;
import com.myroutine.user.enums.Gender;
import com.myroutine.user.enums.MeasurementUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "fitness_profiles")
public class FitnessProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private LocalDate dateOfBirth;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Column(precision = 6, scale = 2)
    private BigDecimal heightCm;
    @Column(precision = 7, scale = 3)
    private BigDecimal startingWeightKg;
    @Column(precision = 7, scale = 3)
    private BigDecimal targetWeightKg;
    @Enumerated(EnumType.STRING)
    private ActivityLevel activityLevel;
    @Enumerated(EnumType.STRING)
    private FitnessGoal fitnessGoal;
    private Integer dailyCalorieTarget;
    @Column(precision = 7, scale = 2)
    private BigDecimal dailyProteinTargetGrams;
    @Column(precision = 8, scale = 2)
    private BigDecimal dailyWaterTargetMl;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    private MeasurementUnit preferredWeightUnit = MeasurementUnit.KG;
    @Column(nullable = false, length = 64)
    private String timeZone = "UTC";
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    protected FitnessProfile() {}
    public FitnessProfile(User user) { this.user = user; }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate value) { dateOfBirth = value; }
    public Gender getGender() { return gender; }
    public void setGender(Gender value) { gender = value; }
    public BigDecimal getHeightCm() { return heightCm; }
    public void setHeightCm(BigDecimal value) { heightCm = value; }
    public BigDecimal getStartingWeightKg() { return startingWeightKg; }
    public void setStartingWeightKg(BigDecimal value) { startingWeightKg = value; }
    public BigDecimal getTargetWeightKg() { return targetWeightKg; }
    public void setTargetWeightKg(BigDecimal value) { targetWeightKg = value; }
    public ActivityLevel getActivityLevel() { return activityLevel; }
    public void setActivityLevel(ActivityLevel value) { activityLevel = value; }
    public FitnessGoal getFitnessGoal() { return fitnessGoal; }
    public void setFitnessGoal(FitnessGoal value) { fitnessGoal = value; }
    public Integer getDailyCalorieTarget() { return dailyCalorieTarget; }
    public void setDailyCalorieTarget(Integer value) { dailyCalorieTarget = value; }
    public BigDecimal getDailyProteinTargetGrams() { return dailyProteinTargetGrams; }
    public void setDailyProteinTargetGrams(BigDecimal value) { dailyProteinTargetGrams = value; }
    public BigDecimal getDailyWaterTargetMl() { return dailyWaterTargetMl; }
    public void setDailyWaterTargetMl(BigDecimal value) { dailyWaterTargetMl = value; }
    public MeasurementUnit getPreferredWeightUnit() { return preferredWeightUnit; }
    public void setPreferredWeightUnit(MeasurementUnit value) { preferredWeightUnit = value; }
    public String getTimeZone() { return timeZone; }
    public void setTimeZone(String value) { timeZone = value; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
