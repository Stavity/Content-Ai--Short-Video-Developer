package com.dxm.contentai.conversation;

import java.util.Arrays;

public enum PromptScenario {
    ACCOUNT_POSITIONING("账号定位"),
    TOPIC_PLANNING("选题策划"),
    VIDEO_SCRIPT("视频脚本"),
    TITLE_COVER("标题封面"),
    SHOOTING_EDITING("拍摄剪辑"),
    PUBLISH_OPERATION("发布运营"),
    DATA_REVIEW("数据复盘"),
    AI_EFFICIENCY("AI提效");

    private final String label;

    PromptScenario(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static PromptScenario fromNullable(String value) {
        if (value == null || value.isBlank()) {
            return VIDEO_SCRIPT;
        }
        return Arrays.stream(values())
                .filter(scenario -> scenario.name().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElse(VIDEO_SCRIPT);
    }
}
