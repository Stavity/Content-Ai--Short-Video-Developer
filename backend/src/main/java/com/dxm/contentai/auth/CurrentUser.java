package com.dxm.contentai.auth;

import com.dxm.contentai.user.CreatorType;
import com.dxm.contentai.user.UserTier;

public record CurrentUser(
        Long id,
        String username,
        String nickname,
        UserTier tier,
        CreatorType creatorType
) {
}
