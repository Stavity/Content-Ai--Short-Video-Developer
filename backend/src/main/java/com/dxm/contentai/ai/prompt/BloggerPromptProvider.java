package com.dxm.contentai.ai.prompt;

import com.dxm.contentai.conversation.PromptScenario;
import org.springframework.stereotype.Component;

@Component
public class BloggerPromptProvider {

    private final ScenarioPromptCatalog promptCatalog;

    public BloggerPromptProvider(ScenarioPromptCatalog promptCatalog) {
        this.promptCatalog = promptCatalog;
    }

    public String systemPrompt(PromptScenario scenario) {
        return BaseBloggerPrompt.PROMPT + "\n\n" + promptCatalog.promptOf(scenario);
    }
}
