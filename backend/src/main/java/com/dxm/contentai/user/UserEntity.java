package com.dxm.contentai.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(length = 64)
    private String nickname;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private UserTier tier = UserTier.FREE;

    @Enumerated(EnumType.STRING)
    @Column(name = "creator_type", nullable = false, length = 64)
    private CreatorType creatorType = CreatorType.PERSONAL_CREATOR;

    @Column(name = "daily_quota", nullable = false)
    private int dailyQuota = UserTier.FREE.dailyQuota();

    @Column(name = "used_count_today", nullable = false)
    private int usedCountToday;

    @Column(name = "last_usage_date")
    private LocalDate lastUsageDate;

    @Column(name = "monthly_quota", nullable = false)
    private int monthlyQuota = UserTier.FREE.monthlyQuota();

    @Column(name = "used_count_month", nullable = false)
    private int usedCountMonth;

    @Column(name = "quota_reset_date")
    private LocalDate quotaResetDate;

    @Column(name = "pro_expires_at")
    private LocalDateTime proExpiresAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public UserTier getTier() {
        return tier;
    }

    public void setTier(UserTier tier) {
        this.tier = tier;
        this.dailyQuota = tier.dailyQuota();
        this.monthlyQuota = tier.monthlyQuota();
    }

    public CreatorType getCreatorType() {
        return creatorType;
    }

    public void setCreatorType(CreatorType creatorType) {
        this.creatorType = creatorType;
    }

    public int getDailyQuota() {
        return dailyQuota;
    }

    public int getMonthlyQuota() {
        return monthlyQuota;
    }

    public void setMonthlyQuota(int monthlyQuota) {
        this.monthlyQuota = monthlyQuota;
        this.dailyQuota = monthlyQuota;
    }

    public int getUsedCountToday() {
        return usedCountToday;
    }

    public void setUsedCountToday(int usedCountToday) {
        this.usedCountToday = usedCountToday;
    }

    public LocalDate getLastUsageDate() {
        return lastUsageDate;
    }

    public void setLastUsageDate(LocalDate lastUsageDate) {
        this.lastUsageDate = lastUsageDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public int getUsedCountMonth() {
        return usedCountMonth;
    }

    public void setUsedCountMonth(int usedCountMonth) {
        this.usedCountMonth = usedCountMonth;
    }

    public LocalDate getQuotaResetDate() {
        return quotaResetDate;
    }

    public void setQuotaResetDate(LocalDate quotaResetDate) {
        this.quotaResetDate = quotaResetDate;
    }

    public LocalDateTime getProExpiresAt() {
        return proExpiresAt;
    }

    public void setProExpiresAt(LocalDateTime proExpiresAt) {
        this.proExpiresAt = proExpiresAt;
    }

    public int remainingQuota(LocalDate today) {
        if (quotaResetDate == null || !today.isBefore(quotaResetDate)) {
            return monthlyQuota;
        }
        return Math.max(0, monthlyQuota - usedCountMonth);
    }
}
