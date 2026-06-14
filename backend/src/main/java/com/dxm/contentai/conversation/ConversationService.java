package com.dxm.contentai.conversation;

import com.dxm.contentai.ai.prompt.BloggerPromptProvider;
import com.dxm.contentai.auth.CurrentUser;
import com.dxm.contentai.auth.CurrentUserContext;
import com.dxm.contentai.conversation.dto.AskResponse;
import com.dxm.contentai.conversation.dto.ConversationRecordResponse;
import com.dxm.contentai.conversation.dto.TaskStatusResponse;
import com.dxm.contentai.profile.CreatorProfileService;
import com.dxm.contentai.task.AiTaskMessage;
import com.dxm.contentai.task.AiTaskProducer;
import com.dxm.contentai.task.TaskNotFoundException;
import com.dxm.contentai.user.UserEntity;
import com.dxm.contentai.user.UserService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConversationService {

    private static final DateTimeFormatter TASK_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final ConversationRepository repository;
    private final ConversationThreadRepository threadRepository;
    private final BloggerPromptProvider promptProvider;
    private final AiTaskProducer taskProducer;
    private final UserService userService;
    private final CreatorProfileService profileService;

    public ConversationService(ConversationRepository repository,
                               ConversationThreadRepository threadRepository,
                               BloggerPromptProvider promptProvider,
                               AiTaskProducer taskProducer,
                               UserService userService,
                               CreatorProfileService profileService) {
        this.repository = repository;
        this.threadRepository = threadRepository;
        this.promptProvider = promptProvider;
        this.taskProducer = taskProducer;
        this.userService = userService;
        this.profileService = profileService;
    }

    @Transactional
    public AskResponse ask(String question, String scenarioValue) {
        CurrentUser currentUser = CurrentUserContext.get();
        UserEntity user = userService.requireAvailableUser(currentUser.id());
        PromptScenario scenario = PromptScenario.fromNullable(scenarioValue);
        ConversationEntity entity = new ConversationEntity();
        entity.setTaskId(generateTaskId());
        entity.setUser(user);
        entity.setQuestion(question.trim());
        entity.setScenario(scenario);
        entity.setRolePrompt(promptProvider.systemPrompt(scenario) + profileService.promptContextForUser(user.getId()));
        entity.setStatus(AiTaskStatus.PENDING);
        ConversationEntity saved = repository.saveAndFlush(entity);

        taskProducer.publish(new AiTaskMessage(
                saved.getTaskId(),
                saved.getId(),
                saved.getQuestion(),
                0,
                LocalDateTime.now()
        ));

        userService.increaseUsage(user);
        return toAskResponse(saved);
    }

    @Transactional(readOnly = true)
    public TaskStatusResponse getTaskStatus(String taskId) {
        CurrentUser currentUser = CurrentUserContext.get();
        return repository.findByTaskIdAndUserId(taskId, currentUser.id())
                .map(this::toTaskStatusResponse)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
    }

    @Transactional(readOnly = true)
    public List<ConversationRecordResponse> recent(int limit) {
        CurrentUser currentUser = CurrentUserContext.get();
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return repository.findByUserIdOrderByCreatedAtDesc(currentUser.id(), PageRequest.of(0, safeLimit))
                .stream()
                .map(this::toRecordResponse)
                .toList();
    }

    @Transactional
    public TaskStatusResponse regenerate(String taskId, String targetScenario) {
        CurrentUser currentUser = CurrentUserContext.get();
        ConversationEntity original = repository.findByTaskIdAndUserId(taskId, currentUser.id())
                .orElseThrow(() -> new TaskNotFoundException(taskId));
        PromptScenario scenario = PromptScenario.fromNullable(targetScenario);
        // Submit as new task with target scenario
        UserEntity user = userService.requireAvailableUser(currentUser.id());
        ConversationEntity entity = new ConversationEntity();
        entity.setTaskId(generateTaskId());
        entity.setUser(user);
        entity.setQuestion(original.getQuestion());
        entity.setScenario(scenario);
        entity.setRolePrompt(promptProvider.systemPrompt(scenario) + profileService.promptContextForUser(user.getId()));
        entity.setStatus(AiTaskStatus.PENDING);
        entity.setParentTaskId(taskId);
        ConversationEntity saved = repository.saveAndFlush(entity);
        taskProducer.publish(new AiTaskMessage(saved.getTaskId(), saved.getId(), saved.getQuestion(), 0, LocalDateTime.now()));
        userService.increaseUsage(user);
        return toTaskStatusResponse(saved);
    }

    @Transactional
    public TaskStatusResponse followUp(String taskId, String followUpQuestion) {
        CurrentUser currentUser = CurrentUserContext.get();
        ConversationEntity original = repository.findByTaskIdAndUserId(taskId, currentUser.id())
                .orElseThrow(() -> new TaskNotFoundException(taskId));
        String contextualQuestion = buildFollowUpContext(original) + "\n---\n用户追问：" + followUpQuestion;
        UserEntity user = userService.requireAvailableUser(currentUser.id());
        PromptScenario scenario = original.getScenario();
        ConversationEntity entity = new ConversationEntity();
        entity.setTaskId(generateTaskId());
        entity.setUser(user);
        entity.setQuestion(contextualQuestion);
        entity.setScenario(scenario);
        entity.setRolePrompt(promptProvider.systemPrompt(scenario) + profileService.promptContextForUser(user.getId()));
        entity.setStatus(AiTaskStatus.PENDING);
        entity.setParentTaskId(taskId);
        if (original.getThreadId() != null) {
            entity.setThreadId(original.getThreadId());
        }
        ConversationEntity saved = repository.saveAndFlush(entity);
        taskProducer.publish(new AiTaskMessage(saved.getTaskId(), saved.getId(), saved.getQuestion(), 0, LocalDateTime.now()));
        userService.increaseUsage(user);
        return toTaskStatusResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ConversationRecordResponse> threadConversations(Long threadId) {
        CurrentUser currentUser = CurrentUserContext.get();
        ConversationThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new IllegalArgumentException("线程不存在"));
        if (!thread.getUser().getId().equals(currentUser.id())) {
            throw new IllegalArgumentException("无权访问该线程");
        }
        return repository.findByThreadIdOrderByCreatedAtAsc(threadId)
                .stream().map(this::toRecordResponse).toList();
    }

    private String buildFollowUpContext(ConversationEntity original) {
        StringBuilder sb = new StringBuilder();
        sb.append("原始问题：").append(original.getQuestion()).append("\n");
        if (original.getAnswer() != null) {
            String answer = original.getAnswer();
            int len = Math.min(answer.length(), 2000);
            sb.append("原始回答：").append(answer, 0, len);
        }
        return sb.toString();
    }

    private String generateTaskId() {
        return LocalDateTime.now().format(TASK_TIME_FORMAT) + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private AskResponse toAskResponse(ConversationEntity entity) {
        return new AskResponse(
                entity.getId(),
                entity.getTaskId(),
                entity.getQuestion(),
                entity.getScenario().name(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }

    private TaskStatusResponse toTaskStatusResponse(ConversationEntity entity) {
        return new TaskStatusResponse(
                entity.getId(),
                entity.getTaskId(),
                entity.getQuestion(),
                entity.getScenario().name(),
                entity.getStatus(),
                entity.getAnswer(),
                entity.getErrorMessage(),
                entity.getCreatedAt(),
                entity.getCompletedAt()
        );
    }

    private ConversationRecordResponse toRecordResponse(ConversationEntity entity) {
        return new ConversationRecordResponse(
                entity.getId(),
                entity.getTaskId(),
                entity.getQuestion(),
                entity.getScenario().name(),
                entity.getStatus(),
                entity.getAnswer(),
                entity.getCreatedAt()
        );
    }
}
