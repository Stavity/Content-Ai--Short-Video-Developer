package com.dxm.contentai.user.dto;

public record LoginResponse(
        String token,
        UserResponse user
) {
}
