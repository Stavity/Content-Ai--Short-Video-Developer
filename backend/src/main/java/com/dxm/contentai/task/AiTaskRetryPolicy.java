package com.dxm.contentai.task;

import org.springframework.stereotype.Component;

@Component
public class AiTaskRetryPolicy {

    private final AiTaskProperties properties;

    public AiTaskRetryPolicy(AiTaskProperties properties) {
        this.properties = properties;
    }

    public boolean canRetry(int retryCount) {
        return retryCount < properties.maxRetryCount();
    }

    public int nextRetryCount(int retryCount) {
        return retryCount + 1;
    }
}
