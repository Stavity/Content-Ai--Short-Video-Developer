package com.dxm.contentai.profile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatorProfileRequest(
        @NotBlank(message = "请选择主要平台")
        @Size(max = 64, message = "平台不能超过 64 字")
        String platform,

        @NotBlank(message = "请选择粉丝阶段")
        @Size(max = 64, message = "粉丝阶段不能超过 64 字")
        String followerRange,

        @NotBlank(message = "请输入内容赛道")
        @Size(max = 100, message = "内容赛道不能超过 100 字")
        String contentNiche,

        @NotBlank(message = "请选择创作阶段")
        @Size(max = 64, message = "创作阶段不能超过 64 字")
        String creatorStage,

        @NotBlank(message = "请选择当前目标")
        @Size(max = 64, message = "当前目标不能超过 64 字")
        String primaryGoal,

        @Size(max = 500, message = "主要困难不能超过 500 字")
        String painPoints
) {
}
