package com.dxm.contentai.conversation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AskRequest(
        @NotBlank(message = "不能为空")
        @Size(max = 2000, message = "不能超过 2000 字")
        String question,
        String scenario
) {
}
