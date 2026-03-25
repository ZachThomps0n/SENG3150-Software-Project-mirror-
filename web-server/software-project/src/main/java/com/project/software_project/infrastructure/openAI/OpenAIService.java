package com.project.software_project.infrastructure.openAI;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;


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

    public String queryAssistant(String message) {
        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
            .model("gpt-4o")
            .addUserMessage(message)                
            .build();
                    
        ChatCompletion completion = client.chat().completions().create(params);
                
        return completion.choices().get(0).message().content().orElse("");
    }

    public String fileHandling(String s3Key) {  
        String prompt = "What is the file about";
        try {
            Path tempFile = s3Service.getObject(s3Key);

            String pdfText;
            try (PDDocument document = Loader.loadPDF(tempFile.toFile())) {
                PDFTextStripper stripper = new PDFTextStripper();
                pdfText = stripper.getText(document);
            }
            Files.deleteIfExists(tempFile);

            if (pdfText.length() <= 50000) {
                return queryAssistant("Here are the documents:\n\n" + pdfText + "\n\n" + prompt);
            }

            //handle chunks with summaries
            List<String> chunks = splitIntoChunks(pdfText, 50000);
            StringBuilder combinedSummary = new StringBuilder();

            for(int i = 0 ; i < chunks.size(); i++) {
                String chunkSummary = queryAssistant(
                    "Summarise this chunk (" + (i+1) + " of " + chunks.size() +
                    ") of one document:\n\n" + chunks.get(i)
                );
                combinedSummary.append("Section ").append(i+1).append(":\n");
                combinedSummary.append(chunkSummary).append("\n\n");
                System.out.println(chunkSummary);
            }
            
            return queryAssistant(combinedSummary + "\n\n" + prompt);
        } catch (IOException e) {
               log.error("create temp file error: ", e);
        }
        return null; //Check this on returned value for errors
    }  
    
    //Helper method to chunk pdf texts, to better fit into chat contexts. We may loose some level of context though
    public List<String> splitIntoChunks(String text, int chunkSize) {
        List<String> chunks = new ArrayList<>();
        for (int i = 0; i < text.length(); i += chunkSize) {
            chunks.add(text.substring(i, Math.min(i + chunkSize, text.length())));
        }
        return chunks;
    }


    
}
