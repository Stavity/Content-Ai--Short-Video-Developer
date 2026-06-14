package com.dxm.contentai.task;

import java.time.LocalDateTime;
import java.util.Map;

public record AiTaskMessage(
        String taskId,
        Long recordId,
        String question,
        int retryCount,
        LocalDateTime createdAt
) {

    public Map<String, String> toMap() {
        return Map.of(
                "taskId", taskId,
                "recordId", String.valueOf(recordId),
                "question", question,
                "retryCount", String.valueOf(retryCount),
                "createdAt", createdAt.toString()
        );
    }

    public static AiTaskMessage fromMap(Map<Object, Object> body) {
        return new AiTaskMessage(
                stringValue(body, "taskId"),
                Long.valueOf(stringValue(body, "recordId")),
                stringValue(body, "question"),
                Integer.parseInt(stringValue(body, "retryCount")),
                LocalDateTime.parse(stringValue(body, "createdAt"))
        );
    }

    private static String stringValue(Map<Object, Object> body, String key) {
        Object value = body.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Redis Stream message missing field: " + key);
        }
        return value.toString();
    }
}
