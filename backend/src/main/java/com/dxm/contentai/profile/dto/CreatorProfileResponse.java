package com.dxm.contentai.profile.dto;

public record CreatorProfileResponse(
        Long id,
        String platform,
        String followerRange,
        String contentNiche,
        String creatorStage,
        String primaryGoal,
        String painPoints
) {
}
