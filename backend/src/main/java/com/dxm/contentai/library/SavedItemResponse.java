package com.dxm.contentai.library;

import java.time.LocalDateTime;

public record SavedItemResponse(
        Long id,
        String taskId,
        String itemType,
        String sectionTitle,
        String title,
        String content,
        String tags,
        LocalDateTime createdAt
) {
    static SavedItemResponse from(SavedItem entity) {
        return new SavedItemResponse(
                entity.getId(),
                entity.getTaskId(),
                entity.getItemType(),
                entity.getSectionTitle(),
                entity.getTitle(),
                entity.getContent(),
                entity.getTags(),
                entity.getCreatedAt()
        );
    }
}
