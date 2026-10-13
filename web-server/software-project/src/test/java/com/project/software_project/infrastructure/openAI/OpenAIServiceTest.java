package com.project.software_project.infrastructure.openAI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.List;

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

    // @Test
    // void guidedChats_whenAIThrows_returnsNull() {
    // when(mockOpenAIExternalAccess.formattedQueryAssistant(anyString(),
    // anyString()))
    // .thenThrow(new RuntimeException("boom"));

    // assertNull(openAIService.guidedChats("Explain", "q"));
    // }

    @Test
    void splitIntoChunks_splitsAtBoundaries() {
        var chunks = openAIService.splitIntoChunks("a".repeat(100001), 50000);

        assertEquals(3, chunks.size());
        assertEquals(50_000, chunks.get(0).length());
        assertEquals(1, chunks.get(2).length());
    }

    @Test
    void splitIntoChunks_emptyText_returnsNoChunks() {
        assertTrue(openAIService.splitIntoChunks("", 50000).isEmpty());
    }

    @Test
    void fileHandlingSummaries_nullTempFile_returnsEmptyString() {
        when(s3Service.getObject("k")).thenReturn(null);

        assertEquals("", openAIService.fileHandlingSummaries(List.of("k")));
    }
}
