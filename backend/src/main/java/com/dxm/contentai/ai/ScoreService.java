package com.dxm.contentai.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ScoreService {

    private final ChatClient.Builder chatClientBuilder;

    public ScoreService(ChatClient.Builder chatClientBuilder) {
        this.chatClientBuilder = chatClientBuilder;
    }

    private static final String SCORE_PROMPT = """
        你是一个短视频内容评分专家。请对以下内容打分（满分100），并给出各项得分和扣分原因。

        评分维度：
        - 如果是标题：点击吸引力(30)、搜索友好度(20)、平台适配(20)、真实性(15)、差异化(15)
        - 如果是脚本：前3秒钩子(25)、信息密度(20)、节奏控制(20)、互动引导(20)、平台适配(15)

        请以JSON格式返回：{"total":85,"breakdown":[{"dimension":"点击吸引力","score":25,"maxScore":30,"reason":"xxx"}],"suggestions":["xxx"]}
        """;

    public Map<String, Object> score(String content, String contentType) {
        try {
            String result = chatClientBuilder.build().prompt()
                    .system(SCORE_PROMPT)
                    .user("内容类型：" + contentType + "\n内容：" + content)
                    .call().content();
            // Return as structured map (in production, parse JSON properly)
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("raw", result);
            return response;
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }
}
