package com.dxm.contentai.template;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "templates")
public class Template {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 64)
    private String category;
    @Column(length = 500)
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;
    @Column(name = "usage_count")
    private int usageCount;
    @Column(name = "is_premium")
    private boolean premium;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    public Long getId() { return id; }
    public String getCategory() { return category; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getContent() { return content; }
    public int getUsageCount() { return usageCount; }
    public boolean isPremium() { return premium; }
    public void setUsageCount(int usageCount) { this.usageCount = usageCount; }
}
