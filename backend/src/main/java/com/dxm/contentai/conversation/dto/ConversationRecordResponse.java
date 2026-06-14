package com.dxm.contentai.conversation.dto;

import com.dxm.contentai.conversation.AiTaskStatus;
import java.time.LocalDateTime;

public record ConversationRecordResponse(
        Long id,
        String taskId,
        String question,
        String scenario,
        AiTaskStatus status,
        String answer,
        LocalDateTime createdAt
) {
}
