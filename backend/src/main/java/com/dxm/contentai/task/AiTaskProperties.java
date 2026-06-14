package com.dxm.contentai.task;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ai-task")
public record AiTaskProperties(
        String streamKey,
        String consumerGroup,
        String consumerName,
        long pollIntervalMs,
        int maxRetryCount
) {
}
