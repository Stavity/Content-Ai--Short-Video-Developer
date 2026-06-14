package com.dxm.contentai.recommend;

import com.dxm.contentai.user.UserEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_behavior_logs")
public class UserBehaviorLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;
    @Column(name = "action_type", length = 64)
    private String actionType;
    @Column(length = 64)
    private String scenario;
    @Column(name = "task_id", length = 64)
    private String taskId;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    public UserBehaviorLog() {}
    public UserBehaviorLog(UserEntity user, String actionType, String scenario, String taskId) {
        this.user = user; this.actionType = actionType; this.scenario = scenario; this.taskId = taskId;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public UserEntity getUser() { return user; }
    public void setUser(UserEntity user) { this.user = user; }
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public String getScenario() { return scenario; }
    public void setScenario(String scenario) { this.scenario = scenario; }
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
