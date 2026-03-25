package com.project.software_project.infrastructure.openAI;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.*;
import com.openai.models.files.FileCreateParams;
import com.openai.models.files.FileObject;
import com.openai.models.files.FilePurpose;
import com.openai.models.vectorstores.VectorStoreCreateParams;
import com.project.software_project.infrastructure.storage.s3.S3Service;
import com.openai.models.ChatModel;


@Service
public class OpenAIService {

    private static final Logger log = LoggerFactory.getLogger(OpenAIService.class);

    private final OpenAIClient client;

    @Autowired
    private S3Service s3Service;

    public OpenAIService() {
        String key = System.getProperty("AI_SANDBOX_KEY");

        this.client = OpenAIOkHttpClient.builder()
            .apiKey(key)
            .baseUrl("https://aisandbox-admin.newcastle.edu.au/")
            .build();

    }

    public void ai() {  
        String prompt = "What is the file about";
        try {

            // Path tempFile = Files.createTempFile("openai-upload-", ".pdf");
            String testKey = "9a3445a0-3f41-432f-a163-f886c7f6ec0d-1773214331_376__lecture08slides_(1).pdf";
            Path tempFile = s3Service.getObject(testKey);
            System.out.println(tempFile);
            FileObject uploadedFile = client.files().create(
                FileCreateParams.builder()
                    .file(tempFile)
                    .purpose(FilePurpose.USER_DATA)
                    .build()
            );
            System.out.println("FO" + uploadedFile);
            Files.deleteIfExists(tempFile);
            ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model("gpt-4o")
                .addUserMessage(uploadedFile.id() + "\n\n" + prompt)                
                .build();
    
                
                ChatCompletion completion = client.chat().completions().create(params);
                
                System.out.println(completion.choices().get(0).message().content().orElse(""));
                
        } catch (IOException e) {
               log.error("create temp file error: ", e);
        }
    }
        
        // ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
        //     .model("gpt-4o")
        //     .addUserMessage(List.of(
        //         ChatCompletionContentPart.ofText(
        //             ChatCompletionContentPartText.builder()
        //                 .text(prompt)
        //                 .build();
        //         ),
        //         // ChatCompletionContentPart.ofFile(
        //         //     ChatCompletionContentPartFile.builder()
        //         //         .file(
        //         //             ChatCompletionContentPartFile.File.builder()
        //         //             .fileId(uploadedFile.id())
        //         //             .build())
        //         // .build())
        //     ))
        //     .build();
    
}
