package com.myroutine.weight.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.myroutine.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "weight_entries", uniqueConstraints = @UniqueConstraint(
        name = "uk_weight_user_date", columnNames = {"user_id", "entry_date"}))
public class WeightEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;
    @Column(nullable = false, precision = 7, scale = 3)
    private BigDecimal weightKg;
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    protected WeightEntry() {}
    public WeightEntry(User user, LocalDate entryDate, BigDecimal weightKg) {
        this.user = user;
        this.entryDate = entryDate;
        this.weightKg = weightKg;
    }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate value) { entryDate = value; }
    public BigDecimal getWeightKg() { return weightKg; }
    public void setWeightKg(BigDecimal value) { weightKg = value; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
