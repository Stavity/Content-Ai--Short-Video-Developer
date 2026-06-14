package com.dxm.contentai.dashboard;

import com.dxm.contentai.auth.CurrentUser;
import com.dxm.contentai.auth.CurrentUserContext;
import com.dxm.contentai.common.ApiResponse;
import com.dxm.contentai.conversation.ConversationEntity;
import com.dxm.contentai.conversation.ConversationRepository;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final ConversationRepository conversationRepository;

    public DashboardController(ConversationRepository conversationRepository) {
        this.conversationRepository = conversationRepository;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> dashboard() {
        CurrentUser u = CurrentUserContext.get();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("recentCount", 0);
        data.put("pendingReview", 0);
        data.put("weeklyPlan", 0);
        data.put("nextAction", Map.of("message", "创建你的第一个内容计划", "scenario", "VIDEO_SCRIPT"));
        return ApiResponse.success(data);
    }
}
