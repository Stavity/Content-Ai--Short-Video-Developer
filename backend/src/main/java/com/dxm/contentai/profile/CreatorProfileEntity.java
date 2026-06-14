package com.dxm.contentai.profile;

import com.dxm.contentai.user.UserEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "creator_profiles")
public class CreatorProfileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private UserEntity user;

    @Column(nullable = false, length = 64)
    private String platform;

    @Column(name = "follower_range", nullable = false, length = 64)
    private String followerRange;

    @Column(name = "content_niche", nullable = false, length = 100)
    private String contentNiche;

    @Column(name = "creator_stage", nullable = false, length = 64)
    private String creatorStage;

    @Column(name = "primary_goal", nullable = false, length = 64)
    private String primaryGoal;

    @Column(name = "pain_points")
    private String painPoints;

    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "account_name", length = 100)
    private String accountName;
    @Column(name = "account_bio", columnDefinition = "TEXT")
    private String accountBio;
    @Column(name = "target_audience", columnDefinition = "TEXT")
    private String targetAudience;
    @Column(name = "content_style", length = 100)
    private String contentStyle;
    @Column(name = "available_devices", columnDefinition = "TEXT")
    private String availableDevices;
    @Column(name = "shooting_condition", length = 100)
    private String shootingCondition;
    @Column(name = "weekly_time_budget", length = 50)
    private String weeklyTimeBudget;
    @Column(name = "past_hits", columnDefinition = "TEXT")
    private String pastHits;
    @Column(name = "past_failures", columnDefinition = "TEXT")
    private String pastFailures;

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

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getFollowerRange() {
        return followerRange;
    }

    public void setFollowerRange(String followerRange) {
        this.followerRange = followerRange;
    }

    public String getContentNiche() {
        return contentNiche;
    }

    public void setContentNiche(String contentNiche) {
        this.contentNiche = contentNiche;
    }

    public String getCreatorStage() {
        return creatorStage;
    }

    public void setCreatorStage(String creatorStage) {
        this.creatorStage = creatorStage;
    }

    public String getPrimaryGoal() {
        return primaryGoal;
    }

    public void setPrimaryGoal(String primaryGoal) {
        this.primaryGoal = primaryGoal;
    }

    public String getPainPoints() {
        return painPoints;
    }

    public void setPainPoints(String painPoints) {
        this.painPoints = painPoints;
    }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long v) { this.accountId = v; }
    public String getAccountName() { return accountName; }
    public void setAccountName(String v) { this.accountName = v; }
    public String getAccountBio() { return accountBio; }
    public void setAccountBio(String v) { this.accountBio = v; }
    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String v) { this.targetAudience = v; }
    public String getContentStyle() { return contentStyle; }
    public void setContentStyle(String v) { this.contentStyle = v; }
    public String getAvailableDevices() { return availableDevices; }
    public void setAvailableDevices(String v) { this.availableDevices = v; }
    public String getShootingCondition() { return shootingCondition; }
    public void setShootingCondition(String v) { this.shootingCondition = v; }
    public String getWeeklyTimeBudget() { return weeklyTimeBudget; }
    public void setWeeklyTimeBudget(String v) { this.weeklyTimeBudget = v; }
    public String getPastHits() { return pastHits; }
    public void setPastHits(String v) { this.pastHits = v; }
    public String getPastFailures() { return pastFailures; }
    public void setPastFailures(String v) { this.pastFailures = v; }
}
