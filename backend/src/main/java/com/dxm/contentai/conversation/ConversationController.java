package com.dxm.contentai.conversation;

import com.dxm.contentai.common.ApiResponse;
import com.dxm.contentai.conversation.dto.AskRequest;
import com.dxm.contentai.conversation.dto.AskResponse;
import com.dxm.contentai.conversation.dto.ConversationRecordResponse;
import com.dxm.contentai.conversation.dto.TaskStatusResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Map;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping("/ask")
    public ApiResponse<AskResponse> ask(@Valid @RequestBody AskRequest request) {
        return ApiResponse.success(conversationService.ask(request.question(), request.scenario()));
    }

    @GetMapping("/tasks/{taskId}")
    public ApiResponse<TaskStatusResponse> taskStatus(@PathVariable String taskId) {
        return ApiResponse.success(conversationService.getTaskStatus(taskId));
    }

    @GetMapping("/recent")
    public ApiResponse<List<ConversationRecordResponse>> recent(
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int limit) {
        return ApiResponse.success(conversationService.recent(limit));
    }

    @PostMapping("/tasks/{taskId}/regenerate")
    public ApiResponse<TaskStatusResponse> regenerate(
            @PathVariable String taskId, @RequestBody Map<String, String> body) {
        String target = body.getOrDefault("target", "VIDEO_SCRIPT");
        return ApiResponse.success(conversationService.regenerate(taskId, target));
    }

    @PostMapping("/tasks/{taskId}/follow-up")
    public ApiResponse<TaskStatusResponse> followUp(
            @PathVariable String taskId, @RequestBody Map<String, String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("追问内容不能为空");
        }
        return ApiResponse.success(conversationService.followUp(taskId, question));
    }

    @GetMapping("/threads/{threadId}")
    public ApiResponse<List<ConversationRecordResponse>> threadConversations(@PathVariable Long threadId) {
        return ApiResponse.success(conversationService.threadConversations(threadId));
    }
}
