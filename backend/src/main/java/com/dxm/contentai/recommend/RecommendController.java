package com.dxm.contentai.recommend;

import com.dxm.contentai.auth.CurrentUser;
import com.dxm.contentai.auth.CurrentUserContext;
import com.dxm.contentai.common.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    private final RecommendService recommendService;

    public RecommendController(RecommendService recommendService) {
        this.recommendService = recommendService;
    }

    @GetMapping("/questions")
    public ApiResponse<List<Map<String, Object>>> questions() {
        CurrentUser u = CurrentUserContext.get();
        return ApiResponse.success(recommendService.recommendedQuestions(u.id()));
    }

    @GetMapping("/next-action")
    public ApiResponse<Map<String, Object>> nextAction() {
        CurrentUser u = CurrentUserContext.get();
        return ApiResponse.success(recommendService.nextAction(u.id()));
    }
}
