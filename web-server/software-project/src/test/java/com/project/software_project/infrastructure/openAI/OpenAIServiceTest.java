package com.project.software_project.infrastructure.openAI;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.project.software_project.infrastructure.storage.s3.S3Service;

@ExtendWith(MockitoExtension.class)
public class OpenAIServiceTest {

    // Create an interface for both test and real version
    // which the test mock a response from it

    @Mock
    private S3Service s3Service;

    private OpenAIService openAIService;
    private MockOpenAIExternalAccess mockOpenAIExternalAccess;

    @BeforeEach
    void setUp() {
        mockOpenAIExternalAccess = new MockOpenAIExternalAccess();

        openAIService = new OpenAIService(
                s3Service,
                mockOpenAIExternalAccess);
    }

    @Test
    void guidedChats_returnMessageJson() {
        mockOpenAIExternalAccess.setFormattedResponse("""
                {
                    "message": "Review the key concepts first, then attempt some practice questions."
                }
                """);

        String result = openAIService.guidedChats(
                "Explain",
                "Please explain how to study for a final exam?");

        assertEquals("""
                {
                    "message": "Review the key concepts first, then attempt some practice questions."
                }
                """, result);
    }
}
