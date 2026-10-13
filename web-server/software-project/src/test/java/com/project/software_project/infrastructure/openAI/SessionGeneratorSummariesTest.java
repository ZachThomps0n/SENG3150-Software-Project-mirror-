package com.project.software_project.infrastructure.openAI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.dtos.StudySessionGenerationDto;
import com.project.software_project.entities.Assignment;
import com.project.software_project.entities.CourseContent;
import com.project.software_project.entities.Reflection;
import com.project.software_project.infrastructure.storage.s3.S3Service;
import com.project.software_project.repositories.AssignmentRepository;
import com.project.software_project.repositories.CourseContentRepository;
import com.project.software_project.repositories.ReflectionRepository;
import com.project.software_project.repositories.UserContentRepository;

@ExtendWith(MockitoExtension.class)
public class SessionGeneratorSummariesTest {

    @TempDir
    Path tempDir;

    @Mock
    private S3Service s3Service;
    @Mock
    private CourseContentRepository courseContentRepository;
    @Mock
    private UserContentRepository userContentRepository;
    @Mock
    private ReflectionRepository reflectionRepository;
    @Mock
    private AssignmentRepository assignmentRepository;

    private MockOpenAIExternalAccess mockOpenAIExternalAccess;
    private SessionGenerator sessionGenerator;

    @BeforeEach
    void setUp() {
        mockOpenAIExternalAccess = new MockOpenAIExternalAccess();

        OpenAIService realService = new OpenAIService(s3Service, mockOpenAIExternalAccess);
        sessionGenerator = new SessionGenerator(realService, mockOpenAIExternalAccess, courseContentRepository,
                userContentRepository, reflectionRepository, assignmentRepository);
    }

    @Test
    void generateSessionSuggestion_runsAllSummaries_andPassesThemToAI() throws Exception {
        mockOpenAIExternalAccess.setFormattedResponse("""
                [{"activity":"Practice questions","notes":"n","duration":30,
                  "key":"SENG3150/week3.pdf","fileName":"week3.pdf"}]
                """);

        CourseContent cc = mock(CourseContent.class);
        when(cc.getS3Key()).thenReturn("SENG3150/week3.pdf");
        when(courseContentRepository.findAllCourseById(1L)).thenReturn(List.of(cc));
        when(userContentRepository.findByUserIDAndCourseId(1L, 1L)).thenReturn(List.of());
        when(s3Service.getObject("SENG3150/week3.pdf"))
                .thenReturn(createPdf("Week 3 covers testing."));

        Reflection reflection = mock(Reflection.class);
        when(reflection.getNotes()).thenReturn("Lost focus after 20 minutes");
        when(reflectionRepository.findByUserUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(reflection));

        Assignment assignment = mock(Assignment.class);
        when(assignment.getAssessmentName()).thenReturn("Assignment 1");
        when(assignmentRepository.findAllByCourseId(1L)).thenReturn(List.of(assignment));

        var request = new StudySessionDto.GenerateSessionRequest();
        request.setUserId(1L);
        request.setCourseId(1L);
        request.setDuration(30L);
        request.setEnergy("High");
        request.setGoal("Prepare for final exam");

        var result = sessionGenerator.generateSessionSuggestion(request);

        assertEquals(HttpStatus.OK, result.getStatusCode());

        assertTrue(mockOpenAIExternalAccess.getLastContent().contains("FILE_KEY: SENG3150/week3.pdf"));
        assertTrue(mockOpenAIExternalAccess.getLastContent().contains("Week 3 covers testing."));

        assertTrue(mockOpenAIExternalAccess.getLastContent().contains("This is (1 of 1) of reflections"));
        assertTrue(mockOpenAIExternalAccess.getLastContent().contains("Lost focus after 20 minutes"));

        assertTrue(mockOpenAIExternalAccess.getLastPrompt().contains("Assignment Name: Assignment 1"));
    }

    @Test
    void generateSessionSuggestion_runFileSummary_requireChunks() throws Exception {
        mockOpenAIExternalAccess.setFormattedResponse("""
                [{"activity":"Practice questions","notes":"n","duration":30,
                  "key":"SENG3150/week3.pdf","fileName":"week3.pdf"}]
                """);

        CourseContent cc = mock(CourseContent.class);
        when(cc.getS3Key()).thenReturn("SENG3150/week3.pdf");
        when(courseContentRepository.findAllCourseById(1L)).thenReturn(List.of(cc));
        when(userContentRepository.findByUserIDAndCourseId(1L, 1L)).thenReturn(List.of());
        when(s3Service.getObject("SENG3150/week3.pdf"))
                .thenReturn(createPdf("Week 3 covers testing.".repeat(12000)));

        var request = new StudySessionDto.GenerateSessionRequest();
        request.setUserId(1L);
        request.setCourseId(1L);
        request.setDuration(30L);
        request.setEnergy("High");
        request.setGoal("Prepare for final exam");

        var result = sessionGenerator.generateSessionSuggestion(request);

        assertEquals(HttpStatus.OK, result.getStatusCode());

        List<String> queries = mockOpenAIExternalAccess.getQueries();
        assertTrue(queries.size() > 1);
        assertTrue(queries.get(0).contains("chunk (1 of " + queries.size() + ")"));
        assertTrue(queries.stream().allMatch(q -> q.contains("FILE_KEY: SENG3150/week3.pdf")));

        assertTrue(mockOpenAIExternalAccess.getLastContent().contains("FILE_KEY: SENG3150/week3.pdf"));
        assertTrue(mockOpenAIExternalAccess.getLastContent().contains("Week 3 covers testing."));
    }

    private Path createPdf(String text) throws IOException {
        Path file = tempDir.resolve("week3.pdf");
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                cs.newLineAtOffset(50, 700);
                cs.showText(text);
                cs.endText();
            }
            doc.save(file.toFile());
        }
        return file;
    }

}
