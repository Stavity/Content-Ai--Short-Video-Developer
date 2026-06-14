package com.dxm.contentai.task;

import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class AiTaskProducer {

    private final StringRedisTemplate redisTemplate;
    private final AiTaskProperties properties;

    public AiTaskProducer(StringRedisTemplate redisTemplate, AiTaskProperties properties) {
        this.redisTemplate = redisTemplate;
        this.properties = properties;
    }

    public RecordId publish(AiTaskMessage message) {
        MapRecord<String, String, String> record = StreamRecords
                .string(message.toMap())
                .withStreamKey(properties.streamKey());
        RecordId recordId = redisTemplate.opsForStream().add(record);
        if (recordId == null) {
            throw new IllegalStateException("Redis Stream 投递失败");
        }
        return recordId;
    }
}
