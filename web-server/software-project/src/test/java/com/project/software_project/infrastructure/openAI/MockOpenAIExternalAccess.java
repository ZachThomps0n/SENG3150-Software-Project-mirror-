package com.project.software_project.infrastructure.openAI;

import java.util.ArrayList;
import java.util.List;

public class MockOpenAIExternalAccess implements OpenAIExternalAccess {

    private String formattedResponse;
    private String lastContent;
    private String lastPrompt;
    private final List<String> queries = new ArrayList<>();

    public MockOpenAIExternalAccess() {
        this.formattedResponse = """
                [
                    {
                        "activity": "Practice questions",
                        "notes": "Complete practice questions on the provided material.",
                        "duration": 30,
                        "key": "course/week3.pdf",
                        "fileName": "week3.pdf",
                        "suggestedDate": "2026-09-20"
                    }
                ]
                """;
    }

    public void setFormattedResponse(String formattedResponse) {
        this.formattedResponse = formattedResponse;
    }

    @Override
    public String queryAssistant(String content) {
        queries.add(content);
        return "SUMMARY<" + content + ">";
    }

    @Override
    public String formattedQueryAssistant(String content, String prompt) {
        this.lastContent = content;
        this.lastPrompt = prompt;
        return formattedResponse;
    }

    public String getLastContent() {
        return lastContent;
    }

    public String getLastPrompt() {
        return lastPrompt;
    }

    public List<String> getQueries() {
        return queries;
    }
}
