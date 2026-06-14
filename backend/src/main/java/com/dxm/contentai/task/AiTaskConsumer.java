package com.dxm.contentai.task;

import com.dxm.contentai.ai.AiSolutionService;
import com.dxm.contentai.ai.EmbeddingService;
import com.dxm.contentai.conversation.AiTaskStatus;
import com.dxm.contentai.conversation.ConversationEntity;
import com.dxm.contentai.conversation.ConversationRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AiTaskConsumer {

    private static final Logger log = LoggerFactory.getLogger(AiTaskConsumer.class);

    private final StringRedisTemplate redisTemplate;
    private final AiTaskProperties properties;
    private final AiTaskRetryPolicy retryPolicy;
    private final ConversationRepository repository;
    private final AiSolutionService aiSolutionService;
    private final EmbeddingService embeddingService;
    private final AiTaskProducer producer;

    public AiTaskConsumer(StringRedisTemplate redisTemplate,
                          AiTaskProperties properties,
                          AiTaskRetryPolicy retryPolicy,
                          ConversationRepository repository,
                          AiSolutionService aiSolutionService,
                          EmbeddingService embeddingService,
                          AiTaskProducer producer) {
        this.redisTemplate = redisTemplate;
        this.properties = properties;
        this.retryPolicy = retryPolicy;
        this.repository = repository;
        this.aiSolutionService = aiSolutionService;
        this.embeddingService = embeddingService;
        this.producer = producer;
    }

    @Scheduled(fixedDelayString = "${app.ai-task.poll-interval-ms:1500}")
    public void poll() {
        List<MapRecord<String, Object, Object>> records;
        try {
            records = redisTemplate.opsForStream().read(
                    Consumer.from(properties.consumerGroup(), properties.consumerName()),
                    StreamReadOptions.empty().block(Duration.ofMillis(300)).count(1),
                    StreamOffset.create(properties.streamKey(), ReadOffset.lastConsumed())
            );
        } catch (RedisSystemException ex) {
            log.debug("Redis Stream polling skipped: {}", ex.getMessage());
            return;
        }

        if (records == null || records.isEmpty()) {
            return;
        }

        for (MapRecord<String, Object, Object> record : records) {
            AiTaskMessage message = AiTaskMessage.fromMap(record.getValue());
            try {
                handleMessage(message);
                redisTemplate.opsForStream().acknowledge(properties.streamKey(), properties.consumerGroup(), record.getId());
            } catch (Exception ex) {
                log.warn("AI task failed, taskId={}, message={}", message.taskId(), ex.getMessage(), ex);
                handleFailure(message, ex);
                redisTemplate.opsForStream().acknowledge(properties.streamKey(), properties.consumerGroup(), record.getId());
            }
        }
    }

    @Transactional
    public void handleMessage(AiTaskMessage message) {
        ConversationEntity entity = repository.findByTaskId(message.taskId())
                .orElseThrow(() -> new TaskNotFoundException(message.taskId()));

        if (entity.getStatus() == AiTaskStatus.SUCCEEDED) {
            return;
        }
        if (entity.getStatus() == AiTaskStatus.PROCESSING) {
            return;
        }

        entity.setStatus(AiTaskStatus.PROCESSING);
        entity.setStartedAt(LocalDateTime.now());
        entity.setErrorMessage(null);
        repository.saveAndFlush(entity);

        String systemPrompt = entity.getRolePrompt();
        String answer;
        if (systemPrompt == null || systemPrompt.isBlank()) {
            answer = aiSolutionService.generateSolution(entity.getQuestion(), entity.getScenario());
        } else {
            answer = aiSolutionService.generateSolution(entity.getQuestion(), systemPrompt);
        }
        entity.setAnswer(answer);
        entity.setStatus(AiTaskStatus.SUCCEEDED);
        entity.setModelName(aiSolutionService.modelName());
        entity.setCompletedAt(LocalDateTime.now());
        repository.save(entity);

        embeddingService.tryStoreEmbeddings(entity.getId(), entity.getQuestion(), answer);
    }

    @Transactional
    public void handleFailure(AiTaskMessage message, Exception ex) {
        ConversationEntity entity = repository.findByTaskId(message.taskId()).orElse(null);
        if (entity == null || entity.getStatus() == AiTaskStatus.SUCCEEDED) {
            return;
        }

        int nextRetryCount = retryPolicy.nextRetryCount(entity.getRetryCount());
        entity.setRetryCount(nextRetryCount);
        entity.setErrorMessage(ex.getMessage());

        if (retryPolicy.canRetry(nextRetryCount)) {
            entity.setStatus(AiTaskStatus.PENDING);
            repository.save(entity);
            producer.publish(new AiTaskMessage(
                    message.taskId(),
                    message.recordId(),
                    message.question(),
                    nextRetryCount,
                    LocalDateTime.now()
            ));
        } else {
            entity.setStatus(AiTaskStatus.FAILED);
            entity.setCompletedAt(LocalDateTime.now());
            repository.save(entity);
        }
    }
}
