package com.dxm.contentai.ai;

import com.dxm.contentai.ai.prompt.BloggerPromptProvider;
import com.dxm.contentai.conversation.PromptScenario;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AiSolutionService {

    private final ChatClient chatClient;
    private final BloggerPromptProvider promptProvider;
    private final String modelName;

    public AiSolutionService(ChatClient.Builder chatClientBuilder,
                             BloggerPromptProvider promptProvider,
                             @Value("${spring.ai.dashscope.chat.options.model:qwen-plus}") String modelName) {
        this.chatClient = chatClientBuilder.build();
        this.promptProvider = promptProvider;
        this.modelName = modelName;
    }

    public String generateSolution(String question, PromptScenario scenario) {
        return generateSolution(question, promptProvider.systemPrompt(scenario));
    }

    public String generateSolution(String question, String systemPrompt) {
        return chatClient.prompt()
                .system(systemPrompt)
                .user(question)
                .call()
                .content();
    }

    public String modelName() {
        return modelName;
    }
}
