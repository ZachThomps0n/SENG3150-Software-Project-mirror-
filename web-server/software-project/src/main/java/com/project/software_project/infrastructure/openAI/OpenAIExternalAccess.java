package com.project.software_project.infrastructure.openAI;

public interface OpenAIExternalAccess {
    String formattedQueryAssistant(String content, String prompt);

    String queryAssistant(String content);
}
