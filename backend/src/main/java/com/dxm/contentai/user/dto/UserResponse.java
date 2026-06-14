package com.dxm.contentai.user.dto;

import com.dxm.contentai.user.CreatorType;
import com.dxm.contentai.user.UserTier;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String nickname,
        UserTier tier,
        CreatorType creatorType,
        int dailyQuota,
        int remainingQuota,
        int monthlyQuota,
        int remainingMonthlyQuota,
        LocalDate quotaResetDate,
        LocalDateTime proExpiresAt,
        boolean profileCompleted
) {
}
