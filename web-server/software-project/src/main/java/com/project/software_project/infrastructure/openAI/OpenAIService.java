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
import com.project.software_project.entities.Assignment;
import com.project.software_project.entities.Reflection;
import com.project.software_project.infrastructure.storage.s3.S3Service;


import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;


@Service
public class OpenAIService {

    private static final Logger log = LoggerFactory.getLogger(OpenAIService.class);

    private final OpenAIClient client;

    @Autowired
    private S3Service s3Service;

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

    public OpenAIService() {
        String key = System.getProperty("AI_SANDBOX_KEY");

        this.client = OpenAIOkHttpClient.builder()
            .apiKey(key)
            .baseUrl("https://aisandbox-admin.newcastle.edu.au/")
            .build();

    }

    /**
     * General query assistance for access to gpt-4o
     * @param content - Content for the query, usually file summaries, reflections, or a user inputted question
     * @param prompt - A well structured prompt with guard rails, ensuring the result is what is expected (JSON, etc.)
     * @return - String response from AI Model, requires cleaning of the response.
     */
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
     * @param content - Resources provided from the database and a basic prompt combined.
     * @return - String summary response, or any other type requested.
     */
    public String queryAssistant(String content) {
        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
            .model("gpt-4o")
            .addUserMessage(content)                
            .build();
                    
        ChatCompletion completion = client.chat().completions().create(params);
                
        return completion.choices().get(0).message().content().orElse("");
    }

    /**
     * Handle summarising the pdf content into manageable chunks using a context approach.
     * @param s3Keys - List of file keys to be retrieved
     * @return - Summaries of all files.
     */
    public String fileHandlingSummaries(List<String> s3Keys) {  
        try {
            StringBuilder combinedSummary = new StringBuilder();
            combinedSummary.append("IMPORTANT - FILE KEY REFERENCE (use these EXACT keys in your response):\n");

            for(int x = 0; x < s3Keys.size(); x++) {
                String s3Key = s3Keys.get(x);
                
                Path tempFile = s3Service.getObject(s3Key);
                try {
                    combinedSummary.append("FILE ").append(x + 1).append(":\n");
                    combinedSummary.append("  FILE_KEY: ").append(s3Key).append("\n");
                    String pdfText;
                    try (PDDocument document = Loader.loadPDF(tempFile.toFile())) {
                        PDFTextStripper stripper = new PDFTextStripper();
                        pdfText = stripper.getText(document);
                    }
                    Files.deleteIfExists(tempFile);
        
                    if (pdfText.length() <= 1000) {
                        combinedSummary.append("Section ").append(":\n");
                        combinedSummary.append(pdfText).append("\n\n");
                    }
        
                    //handle chunks with summaries
                    List<String> chunks = splitIntoChunks(pdfText, 50000);
        
                    for(int i = 0 ; i < chunks.size(); i++) {
                        String chunkSummary = queryAssistant(
                            "You are summarising chunk (" + (i+1) + " of " + chunks.size() + ") of a document.\n" +
                            "IMPORTANT: In your summary you MUST include this exact line at the top. DO NOT CHANGE FILE_KEY:\n" +
                            "FILE_KEY: " + s3Key + "\n" +
                            "FILE_NAME: derive the FILE_NAME from the FILE_KEY \n\n" +
                            "Summarise the following content, keeping the FILE_KEY and FILE_NAME at the top of your response:\n\n" +
                            chunks.get(i)
                        );
                        combinedSummary.append("Section ").append(i+1).append(":\n");
                        combinedSummary.append(chunkSummary).append("\n\n");
                    }
                } finally {
                    Files.deleteIfExists(tempFile);
                }
                
            }
            return queryAssistant(combinedSummary + "\n\n");

        } catch (IOException e) {
            log.error("create temp file error: ", e);
        }
        return null; //Check this on returned value for errors
    }  

    /**
     * Summarise all the reflections provided.
     * @param reflections - List of reflections from either a user, course, etc.
     * @return - Summary of all reflections.
     */
    public String reflectionSummary(List<Reflection> reflections) {
        try {
            StringBuilder combinedSummary = new StringBuilder();

            for (int i = 0; i < reflections.size(); i++) {
                Reflection reflection = reflections.get(i);

                String summaryContent = "This is (" + (i+1) + " of " + reflections.size() + ") of reflections: \n\n" +
                "Energy Level: "        + reflection.getEnergyLevel()   + "\n" +
                "Focus Rating: "        + reflection.getFocusRating()   + "\n" +
                "Improve Next: "        + reflection.getImproveNext()   + "\n" +
                "Notes: "               + reflection.getNotes()         + "\n" +
                "What Worked Well: "    + reflection.getWorkedWell()    + "\n" +
                "Created At: "          + reflection.getCreatedAt()     + "\n";
                String summary = queryAssistant(summaryContent);
                
                combinedSummary.append("Section ").append(i+1).append(":\n");
                combinedSummary.append(summary).append("\n\n");
            }
            return combinedSummary.toString();
        } catch (Exception e) {
            log.error("Reflection AI summary error: ", e);
        }

        return null;
    }

    /**
     *  Summarise all the assignments provided in the list, to be handled into manageable chunks.
     * @param assignments - List of assignments from a course, or student, etc.
     * @return - Summary of all Assignments
     */
    public String assignmentSummary(List<Assignment> assignments) {
        try {
            StringBuilder combinedSummary = new StringBuilder();

            for (int i = 0; i < assignments.size(); i++) {
                Assignment assignment = assignments.get(i);

                String summaryAssignment = "This is (" + (i+1) + " of " + assignments.size() + ") of assignments for this course: \n\n" +
                "Assignment Name: "     + assignment.getAssessmentName()    + "\n" + 
                "Due Date: "            + assignment.getDue_date()          + "\n" +
                "Weighting: "           + assignment.getWeighting()         + "\n";
                String summary = queryAssistant(summaryAssignment);

                combinedSummary.append("Section ").append(i+1).append(":\n");
                combinedSummary.append(summary).append("\n\n");
            }
            return combinedSummary.toString();
        } catch (Exception e) {
            log.error("Assignment AI summary error: ", e);
        }

        return null;
    }

    /**
     * 
     * @param text - Text scrapped from the PDF to be split into the list.
     * @param chunkSize - Size of the chunk in bytes.
     * @return - List<String> with each string having a max size of chunkSize.
     */
    public List<String> splitIntoChunks(String text, int chunkSize) {
        List<String> chunks = new ArrayList<>();
        for (int i = 0; i < text.length(); i += chunkSize) {
            chunks.add(text.substring(i, Math.min(i + chunkSize, text.length())));
        }
        return chunks;
    }

    public String guidedChats(String mode, String message) {
        try {
            String prompt = """
                You are a study assistant tool helping a student to explain, revise, provide hints, or summarise during their study sessions.

                POSSIBLE MODES:
                - Explain
                - Summarise
                - Hints

                SELECTED MODE: %s
                
                JSON FORMAT:
                {
                    "message": "",
                }

                INSTRUCTIONS:
                - You are to provide a 4 sentence maximum response to the users needs.
                - Return ONLY raw JSON, exactly following the JSON FORMAT SPECIFIED.
                - Follow the JSON format provided.
                - The "message" key must be quoted exactly as shown.
                - Provide a response based on the mode the user has selected.
                - Do not form Political decisions
                - Do not be sexist
                - Do not be racist
                - Have a even opionion and do not favours sides.
                - Do no mention wars specifically from one side and favour it.
            """.formatted(mode);

            return formattedQueryAssistant(message, prompt);
        } catch (Exception e) {
            log.error("Guided Chat AI Error: ", e);
        }
        
        
        return null;
    }

    
}
