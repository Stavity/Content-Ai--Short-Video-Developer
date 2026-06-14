package com.dxm.contentai.billing;

import com.dxm.contentai.auth.CurrentUser;
import com.dxm.contentai.auth.CurrentUserContext;
import com.dxm.contentai.common.ApiResponse;
import com.dxm.contentai.user.UserEntity;
import com.dxm.contentai.user.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/billing")
public class UsageController {

    private final UserRepository userRepository;

    public UsageController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/usage")
    public ApiResponse<Map<String, Object>> usage() {
        CurrentUser u = CurrentUserContext.get();
        UserEntity user = userRepository.findById(u.id()).orElseThrow();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("tier", user.getTier().name());
        stats.put("monthlyQuota", user.getMonthlyQuota());
        stats.put("usedThisMonth", user.getUsedCountMonth());
        stats.put("remaining", user.getMonthlyQuota() - user.getUsedCountMonth());
        stats.put("dailyQuota", user.getTier().dailyQuota());
        stats.put("usedToday", user.getUsedCountToday());
        stats.put("proExpiresAt", user.getProExpiresAt());
        stats.put("quotaResetDate", user.getQuotaResetDate());
        return ApiResponse.success(stats);
    }
}
