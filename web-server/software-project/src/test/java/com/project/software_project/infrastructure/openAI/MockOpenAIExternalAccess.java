package com.project.software_project.infrastructure.openAI;

public class MockOpenAIExternalAccess implements OpenAIExternalAccess {

    private String formattedResponse;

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
        return """
                This is a mock AI summary of the provided content.
                """;
    }

    @Override
    public String formattedQueryAssistant(String content, String prompt) {
        return formattedResponse;
    }
}
