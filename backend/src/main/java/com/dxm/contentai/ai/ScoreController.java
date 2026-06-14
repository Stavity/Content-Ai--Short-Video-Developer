package com.dxm.contentai.ai;

import com.dxm.contentai.common.ApiResponse;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/score")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> score(@RequestBody Map<String, String> body) {
        String content = body.get("content");
        String contentType = body.getOrDefault("contentType", "script");
        return ApiResponse.success(scoreService.score(content, contentType));
    }
}
