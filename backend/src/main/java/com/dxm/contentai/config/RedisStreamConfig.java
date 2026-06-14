package com.dxm.contentai.config;

import com.dxm.contentai.task.AiTaskProperties;
import jakarta.annotation.PostConstruct;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisStreamConfig {

    private final StringRedisTemplate redisTemplate;
    private final AiTaskProperties properties;

    public RedisStreamConfig(StringRedisTemplate redisTemplate, AiTaskProperties properties) {
        this.redisTemplate = redisTemplate;
        this.properties = properties;
    }

    @PostConstruct
    public void createConsumerGroup() {
        try {
            redisTemplate.execute((RedisCallback<Void>) connection -> {
                byte[] streamKey = redisTemplate.getStringSerializer().serialize(properties.streamKey());
                connection.streamCommands().xGroupCreate(streamKey, properties.consumerGroup(), ReadOffset.latest(), true);
                return null;
            });
        } catch (DataAccessException ignored) {
            // Group already exists or Redis is not ready. Runtime operations will expose real connectivity issues.
        }
    }
}
