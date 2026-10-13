package com.project.software_project.infrastructure.openAI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.dtos.StudySessionGenerationDto;
import com.project.software_project.repositories.AssignmentRepository;
import com.project.software_project.repositories.CourseContentRepository;
import com.project.software_project.repositories.ReflectionRepository;
import com.project.software_project.repositories.UserContentRepository;

@ExtendWith(MockitoExtension.class)
public class SessionGeneratorTest {

        @Mock
        private OpenAIService openAIService;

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

                sessionGenerator = new SessionGenerator(
                                openAIService,
                                mockOpenAIExternalAccess,
                                courseContentRepository,
                                userContentRepository,
                                reflectionRepository,
                                assignmentRepository);
        }

        @Test
        void generateSessionGeneration_validAIResponse_mapsCorrectly() {
                mockOpenAIExternalAccess.setFormattedResponse("""
                                [
                                    {
                                        "activity": "Practice questions",
                                        "notes": "Complete practice questions.",
                                        "duration": 30,
                                        "key": "SENG3150/week3.pdf",
                                        "fileName": "week3.pdf"
                                    }
                                ]
                                """);

                when(courseContentRepository.findAllCourseById(1L))
                                .thenReturn(List.of());

                when(userContentRepository.findByUserIDAndCourseId(1L, 1L))
                                .thenReturn(List.of());

                when(reflectionRepository.findByUserUserIdOrderByCreatedAtDesc(1L))
                                .thenReturn(List.of());

                when(assignmentRepository.findAllByCourseId(1L))
                                .thenReturn(List.of());

                when(openAIService.fileHandlingSummaries(anyList()))
                                .thenReturn("");

                when(openAIService.reflectionSummary(anyList()))
                                .thenReturn("");

                when(openAIService.assignmentSummary(anyList()))
                                .thenReturn("");

                StudySessionDto.GenerateSessionRequest request = new StudySessionDto.GenerateSessionRequest();

                request.setUserId(1L);
                request.setCourseId(1L);
                request.setDuration(30L);
                request.setEnergy("High");
                request.setGoal("Prepare for final exam");

                ResponseEntity<StudySessionGenerationDto.AIGenerationResponse> result = sessionGenerator
                                .generateSessionSuggestion(request);

                assertEquals(HttpStatus.OK, result.getStatusCode());
                assertNotNull(result.getBody());

                var sessions = result.getBody().getSessionItems();

                assertEquals(1, sessions.size());
                assertEquals("Practice questions", sessions.get(0).getActivity());
                assertEquals("Complete practice questions.", sessions.get(0).getNotes());
                assertEquals(30, sessions.get(0).getDuration());
                assertEquals("SENG3150/week3.pdf", sessions.get(0).getKey());
                assertEquals("week3.pdf", sessions.get(0).getFileName());
        }

        @Test
        void generateSessionGeneration_validAIResponse_nullFileSummaries_notNullReflectionSummaries() {
                mockOpenAIExternalAccess.setFormattedResponse("""
                                [
                                    {
                                        "activity": "Practice questions",
                                        "notes": "Complete practice questions.",
                                        "duration": 30,
                                        "key": "SENG3150/week3.pdf",
                                        "fileName": "week3.pdf"
                                    }
                                ]
                                """);

                when(courseContentRepository.findAllCourseById(1L))
                                .thenReturn(List.of());

                when(userContentRepository.findByUserIDAndCourseId(1L, 1L))
                                .thenReturn(List.of());

                when(reflectionRepository.findByUserUserIdOrderByCreatedAtDesc(1L))
                                .thenReturn(List.of());

                when(assignmentRepository.findAllByCourseId(1L))
                                .thenReturn(List.of());

                when(openAIService.fileHandlingSummaries(anyList()))
                                .thenReturn(null);

                when(openAIService.reflectionSummary(anyList()))
                                .thenReturn("");

                when(openAIService.assignmentSummary(anyList()))
                                .thenReturn("");

                StudySessionDto.GenerateSessionRequest request = new StudySessionDto.GenerateSessionRequest();

                request.setUserId(1L);
                request.setCourseId(1L);
                request.setDuration(30L);
                request.setEnergy("High");
                request.setGoal("Prepare for final exam");

                ResponseEntity<StudySessionGenerationDto.AIGenerationResponse> result = sessionGenerator
                                .generateSessionSuggestion(request);

                assertEquals(HttpStatus.OK, result.getStatusCode());
                assertNotNull(result.getBody());

                var sessions = result.getBody().getSessionItems();

                assertEquals(1, sessions.size());
                assertEquals("Practice questions", sessions.get(0).getActivity());
                assertEquals("Complete practice questions.", sessions.get(0).getNotes());
                assertEquals(30, sessions.get(0).getDuration());
                assertEquals("SENG3150/week3.pdf", sessions.get(0).getKey());
                assertEquals("week3.pdf", sessions.get(0).getFileName());
        }

        @Test
        void generateSessionGeneration_validAIResponse_wrappingResponse() {
                mockOpenAIExternalAccess.setFormattedResponse("""
                                {
                                    "sessionItems": [
                                        {
                                            "activity": "Practice questions",
                                            "notes": "Complete practice questions.",
                                            "duration": 30,
                                            "key": "SENG3150/week3.pdf",
                                            "fileName": "week3.pdf"
                                        }
                                    ]
                                }
                                                """);
                when(courseContentRepository.findAllCourseById(1L))
                                .thenReturn(List.of());

                when(userContentRepository.findByUserIDAndCourseId(1L, 1L))
                                .thenReturn(List.of());

                when(reflectionRepository.findByUserUserIdOrderByCreatedAtDesc(1L))
                                .thenReturn(List.of());

                when(assignmentRepository.findAllByCourseId(1L))
                                .thenReturn(List.of());

                when(openAIService.fileHandlingSummaries(anyList()))
                                .thenReturn("");

                when(openAIService.reflectionSummary(anyList()))
                                .thenReturn("");

                when(openAIService.assignmentSummary(anyList()))
                                .thenReturn("");

                StudySessionDto.GenerateSessionRequest request = new StudySessionDto.GenerateSessionRequest();

                request.setUserId(1L);
                request.setCourseId(1L);
                request.setDuration(30L);
                request.setEnergy("High");
                request.setGoal("Prepare for final exam");

                ResponseEntity<StudySessionGenerationDto.AIGenerationResponse> result = sessionGenerator
                                .generateSessionSuggestion(request);

                assertEquals(HttpStatus.OK, result.getStatusCode());
                assertNotNull(result.getBody());

                var sessions = result.getBody().getSessionItems();

                assertEquals(1, sessions.size());
                assertEquals("Practice questions", sessions.get(0).getActivity());
                assertEquals("Complete practice questions.", sessions.get(0).getNotes());
                assertEquals(30, sessions.get(0).getDuration());
                assertEquals("SENG3150/week3.pdf", sessions.get(0).getKey());
                assertEquals("week3.pdf", sessions.get(0).getFileName());
        }

        @Test
        void generateSessionGeneration_invalidAIResponse_mapsCorrectly() {
                // Has some malformed JSON response the last ','
                mockOpenAIExternalAccess.setFormattedResponse("""
                                [
                                    {
                                        "activity": "Practice questions",
                                        "notes": "Complete practice questions.",
                                    }
                                ]
                                """);

                when(courseContentRepository.findAllCourseById(1L))
                                .thenReturn(List.of());

                when(userContentRepository.findByUserIDAndCourseId(1L, 1L))
                                .thenReturn(List.of());

                when(reflectionRepository.findByUserUserIdOrderByCreatedAtDesc(1L))
                                .thenReturn(List.of());

                when(assignmentRepository.findAllByCourseId(1L))
                                .thenReturn(List.of());

                when(openAIService.fileHandlingSummaries(anyList()))
                                .thenReturn("");

                when(openAIService.reflectionSummary(anyList()))
                                .thenReturn("");

                when(openAIService.assignmentSummary(anyList()))
                                .thenReturn("");

                StudySessionDto.GenerateSessionRequest request = new StudySessionDto.GenerateSessionRequest();

                request.setUserId(1L);
                request.setCourseId(1L);
                request.setDuration(30L);
                request.setEnergy("High");
                request.setGoal("Prepare for final exam");

                ResponseEntity<StudySessionGenerationDto.AIGenerationResponse> result = sessionGenerator
                                .generateSessionSuggestion(request);

                assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
                assertNull(result.getBody());

                // No more assertions since there is no body
        }

        @Test
        void generateSessionGeneration_nullFileSummaries_nullReflectionSummaries() {
                // Has some malformed JSON response the last ','
                mockOpenAIExternalAccess.setFormattedResponse("""
                                [
                                    {
                                        "activity": "Practice questions",
                                        "notes": "Complete practice questions."
                                    }
                                ]
                                """);

                when(courseContentRepository.findAllCourseById(1L))
                                .thenReturn(List.of());

                when(userContentRepository.findByUserIDAndCourseId(1L, 1L))
                                .thenReturn(List.of());

                when(reflectionRepository.findByUserUserIdOrderByCreatedAtDesc(1L))
                                .thenReturn(List.of());

                when(assignmentRepository.findAllByCourseId(1L))
                                .thenReturn(List.of());

                when(openAIService.fileHandlingSummaries(anyList()))
                                .thenReturn(null);

                when(openAIService.reflectionSummary(anyList()))
                                .thenReturn(null);

                when(openAIService.assignmentSummary(anyList()))
                                .thenReturn("");

                StudySessionDto.GenerateSessionRequest request = new StudySessionDto.GenerateSessionRequest();

                request.setUserId(1L);
                request.setCourseId(1L);
                request.setDuration(30L);
                request.setEnergy("High");
                request.setGoal("Prepare for final exam");

                ResponseEntity<StudySessionGenerationDto.AIGenerationResponse> result = sessionGenerator
                                .generateSessionSuggestion(request);

                assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
                assertNull(result.getBody());
        }

}
