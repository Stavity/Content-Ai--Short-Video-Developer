package com.dxm.contentai.conversation.dto;

import com.dxm.contentai.conversation.AiTaskStatus;
import java.time.LocalDateTime;

public record TaskStatusResponse(
        Long id,
        String taskId,
        String question,
        String scenario,
        AiTaskStatus status,
        String answer,
        String errorMessage,
        LocalDateTime createdAt,
        LocalDateTime completedAt
) {
}
