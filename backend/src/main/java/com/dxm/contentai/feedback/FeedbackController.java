package com.dxm.contentai.feedback;

import com.dxm.contentai.auth.CurrentUser;
import com.dxm.contentai.auth.CurrentUserContext;
import com.dxm.contentai.common.ApiResponse;
import com.dxm.contentai.user.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;

    public FeedbackController(FeedbackRepository feedbackRepository, UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ApiResponse<Feedback> submit(@RequestBody Map<String, String> body) {
        CurrentUser u = CurrentUserContext.get();
        Feedback fb = new Feedback();
        fb.setUser(userRepository.getReferenceById(u.id()));
        fb.setTaskId(body.get("taskId"));
        fb.setRating(body.get("rating"));
        fb.setComment(body.getOrDefault("comment", ""));
        return ApiResponse.success(feedbackRepository.save(fb));
    }

    @GetMapping("/stats/{taskId}")
    public ApiResponse<Map<String, Long>> stats(@PathVariable String taskId) {
        long useful = feedbackRepository.countByTaskIdAndRating(taskId, "USEFUL");
        long useless = feedbackRepository.countByTaskIdAndRating(taskId, "USELESS");
        return ApiResponse.success(Map.of("useful", useful, "useless", useless));
    }
}
