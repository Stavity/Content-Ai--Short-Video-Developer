package com.dxm.contentai.recommend;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RecommendService {

    private final UserBehaviorLogRepository logRepository;

    public RecommendService(UserBehaviorLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public List<Map<String, Object>> recommendedQuestions(Long userId) {
        List<Map<String, Object>> questions = new ArrayList<>();
        List<Object[]> topScenarios = logRepository.topScenarios(userId, PageRequest.of(0, 3));

        for (Object[] row : topScenarios) {
            String scenario = (String) row[0];
            questions.addAll(getExamplesForScenario(scenario));
        }

        if (questions.isEmpty()) {
            questions.addAll(getDefaultExamples());
        }
        return questions.size() > 6 ? questions.subList(0, 6) : questions;
    }

    public Map<String, Object> nextAction(Long userId) {
        Map<String, Object> action = new LinkedHashMap<>();
        List<Object[]> topScenarios = logRepository.topScenarios(userId, PageRequest.of(0, 1));

        if (!topScenarios.isEmpty()) {
            String topScenario = (String) topScenarios.get(0)[0];
            action.put("type", "CONTINUE");
            action.put("message", "你最近经常使用" + scenarioLabel(topScenario) + "，需要深入优化吗？");
            action.put("scenario", topScenario);
        } else {
            action.put("type", "INTRO");
            action.put("message", "从账号定位开始，让 AI 了解你的创作方向");
            action.put("scenario", "ACCOUNT_POSITIONING");
        }
        return action;
    }

    private String scenarioLabel(String s) {
        return switch (s) {
            case "ACCOUNT_POSITIONING" -> "账号定位";
            case "TOPIC_PLANNING" -> "选题策划";
            case "VIDEO_SCRIPT" -> "视频脚本";
            case "TITLE_COVER" -> "标题封面";
            case "SHOOTING_EDITING" -> "拍摄剪辑";
            case "PUBLISH_OPERATION" -> "发布运营";
            case "DATA_REVIEW" -> "数据复盘";
            case "AI_EFFICIENCY" -> "AI提效";
            default -> s;
        };
    }

    private List<Map<String, Object>> getExamplesForScenario(String scenario) {
        Map<String, String> examples = Map.of(
            "TITLE_COVER", "标题点击率低？帮你诊断原因并生成高点击标题",
            "VIDEO_SCRIPT", "脚本完播率怎么提升？分析你的脚本节奏",
            "DATA_REVIEW", "复盘最近一周数据，找增长突破点"
        );
        List<Map<String, Object>> list = new ArrayList<>();
        String q = examples.getOrDefault(scenario, "继续优化你的" + scenarioLabel(scenario));
        list.add(Map.of("question", q, "scenario", scenario));
        return list;
    }

    private List<Map<String, Object>> getDefaultExamples() {
        return List.of(
            Map.of("question", "我是美妆新手博主，第一条视频应该怎么拍?", "scenario", "VIDEO_SCRIPT"),
            Map.of("question", "小红书种草笔记标题怎么写才有真实感?", "scenario", "TITLE_COVER"),
            Map.of("question", "发了几条视频没流量，帮我做数据复盘", "scenario", "DATA_REVIEW")
        );
    }
}
