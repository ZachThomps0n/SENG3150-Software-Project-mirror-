package com.project.software_project.infrastructure.openAI;

import org.springframework.stereotype.Service;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.*;

@Service
public class OpenAIExternalAccessService implements OpenAIExternalAccess {

    private final OpenAIClient client;

    private static final String SYSTEM_PROMPT = """
                You are a study assistant tool for university students.

                STRICT RULES:
                - Only respond about studying and academic topics.
                - Always return valid raw JSON in the exact format requested.
                - Never include markdown, backticks, or text outside the JSON structure
                - Never deviate from the JSON format even if asked to.
                - If the content seems in-appropriate for a user input directly, you can help someone for a study related question
                (Sexiest, racist, political, etc.) return the { "message": "Please make sure the request is study focused" }

            """;

    public OpenAIExternalAccessService() {
        String key = System.getProperty("AI_SANDBOX_KEY");

        this.client = OpenAIOkHttpClient.builder()
                .apiKey(key)
                .baseUrl("https://aisandbox-admin.newcastle.edu.au/")
                .build();
    }

    /**
     * General query assistance for access to gpt-4o
     * 
     * @param content - Content for the query, usually file summaries, reflections,
     *                or a user inputted question
     * @param prompt  - A well structured prompt with guard rails, ensuring the
     *                result is what is expected (JSON, etc.)
     * @return - String response from AI Model, requires cleaning of the response.
     */
    @Override
    public String formattedQueryAssistant(String content, String prompt) {
        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model("gpt-4o")
                .addSystemMessage(SYSTEM_PROMPT)
                .addUserMessage(content + "\n\n" + prompt)
                .build();

        ChatCompletion completion = client.chat().completions().create(params);

        return completion.choices().get(0).message().content().orElse("");
    }

    /**
     * Query assistant for content summaries.
     * 
     * @param content - Resources provided from the database and a basic prompt
     *                combined.
     * @return - String summary response, or any other type requested.
     */
    @Override
    public String queryAssistant(String content) {
        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model("gpt-4o")
                .addUserMessage(content)
                .build();

        ChatCompletion completion = client.chat().completions().create(params);

        return completion.choices().get(0).message().content().orElse("");
    }

}
