package com.dxm.contentai.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "不能为空")
        @Size(min = 3, max = 64, message = "长度必须在 3-64 之间")
        String username,
        @NotBlank(message = "不能为空")
        @Size(min = 6, max = 64, message = "长度必须在 6-64 之间")
        String password,
        @Size(max = 64, message = "不能超过 64 字")
        String nickname,
        String creatorType
) {
}
