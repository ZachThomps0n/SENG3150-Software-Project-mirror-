package com.project.software_project.infrastructure.openAI;

import org.springframework.stereotype.Service;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.openai.models.chat.completions.ChatCompletionUserMessageParam;
import com.openai.models.ChatModel;


@Service
public class OpenAIService {

    private final OpenAIClient client;

    public OpenAIService() {
        String key = System.getProperty("AI_SANDBOX_KEY");

        this.client = OpenAIOkHttpClient.builder()
            .apiKey(key)
            .baseUrl("https://aisandbox-admin.newcastle.edu.au/")
            .build();

    }

    public void ai() {
        System.out.println("client: " + client);

        String prompt = "Test prompt";
       ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
            .model("gpt-5.1")
            .addUserMessage(prompt)
            .build();

        ChatCompletion completion = client.chat().completions().create(params);
        System.out.println(completion.choices().get(0).message().content().orElse(""));
    
    }

    
}
