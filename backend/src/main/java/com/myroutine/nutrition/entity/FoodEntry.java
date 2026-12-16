package com.myroutine.nutrition.entity;

import java.math.BigDecimal;
import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.myroutine.nutrition.enums.MealType;
import com.myroutine.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "food_entries")
public class FoodEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(nullable = false, length = 120)
    private String foodName;
    @Column(nullable = false, precision = 9, scale = 3)
    private BigDecimal quantity;
    @Column(nullable = false, length = 32)
    private String quantityUnit;
    @Column(nullable = false, precision = 9, scale = 2)
    private BigDecimal calories;
    @Column(precision = 8, scale = 2)
    private BigDecimal proteinGrams;
    @Column(precision = 8, scale = 2)
    private BigDecimal carbohydratesGrams;
    @Column(precision = 8, scale = 2)
    private BigDecimal fatGrams;
    @Column(precision = 8, scale = 2)
    private BigDecimal fiberGrams;
    @Column(length = 120)
    private String providerFoodId;
    @Column(length = 24)
    private String foodSource;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MealType mealType;
    @Column(nullable = false)
    private Instant consumedAt;
    @CreationTimestamp @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @UpdateTimestamp @Column(nullable = false)
    private Instant updatedAt;

    protected FoodEntry() {}
    public FoodEntry(User user) { this.user = user; }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getFoodName() { return foodName; }
    public void setFoodName(String v) { foodName = v; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal v) { quantity = v; }
    public String getQuantityUnit() { return quantityUnit; }
    public void setQuantityUnit(String v) { quantityUnit = v; }
    public BigDecimal getCalories() { return calories; }
    public void setCalories(BigDecimal v) { calories = v; }
    public BigDecimal getProteinGrams() { return proteinGrams; }
    public void setProteinGrams(BigDecimal v) { proteinGrams = v; }
    public BigDecimal getCarbohydratesGrams() { return carbohydratesGrams; }
    public void setCarbohydratesGrams(BigDecimal v) { carbohydratesGrams = v; }
    public BigDecimal getFatGrams() { return fatGrams; }
    public void setFatGrams(BigDecimal v) { fatGrams = v; }
    public BigDecimal getFiberGrams() { return fiberGrams; }
    public void setFiberGrams(BigDecimal v) { fiberGrams = v; }
    public String getProviderFoodId() { return providerFoodId; }
    public void setProviderFoodId(String v) { providerFoodId = v; }
    public String getFoodSource() { return foodSource; }
    public void setFoodSource(String v) { foodSource = v; }
    public MealType getMealType() { return mealType; }
    public void setMealType(MealType v) { mealType = v; }
    public Instant getConsumedAt() { return consumedAt; }
    public void setConsumedAt(Instant v) { consumedAt = v; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
