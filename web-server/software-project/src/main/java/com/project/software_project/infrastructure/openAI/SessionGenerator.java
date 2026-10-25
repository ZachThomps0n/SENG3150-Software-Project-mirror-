package com.project.software_project.infrastructure.openAI;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.dtos.StudySessionGenerationDto;
import com.project.software_project.entities.Assignment;
import com.project.software_project.entities.CourseContent;
import com.project.software_project.entities.Reflection;
import com.project.software_project.entities.UserContent;
import com.project.software_project.repositories.AssignmentRepository;
import com.project.software_project.repositories.CourseContentRepository;
import com.project.software_project.repositories.ReflectionRepository;
import com.project.software_project.repositories.UserContentRepository;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class SessionGenerator {

        private final String SESSION_SUGGESTION_FORMAT = "[{\"activity\": null, \"notes\": null, \"duration\": 6, " +
                        "\"key\": \"<exact s3 key>\", \"fileName\": \"<exact file name>\", " +
                        "\"suggestedDate\": \"2026-01-01\"}, {...}]";

        // "The make sure the response JSON format has only " +
        // "Task activity, e.g. Read/skim notes, Practice Questions, etc., notes for the
        // task, and duration for each task as a pair." +
        // "[{activity: null, notes: null, duration: 6, key: <s3 key provided for the
        // specific file>, fileName: <file name> }, {...}]. " +
        // "This is an example and fill with the values you see fit. " +
        // "Make sure the total duration does not pass the total duration the user has
        // requested. JUST RAW JSON.";

        private final OpenAIService openAIService;
        private final OpenAIExternalAccess openAIExternalService;
        private final CourseContentRepository courseContentRepository;
        private final UserContentRepository userContentRepository;
        private final ReflectionRepository reflectionRepository;
        private final AssignmentRepository assignmentRepository;

        public SessionGenerator(
                        OpenAIService openAIService,
                        OpenAIExternalAccess openAIExternalService,
                        CourseContentRepository courseContentRepository,
                        UserContentRepository userContentRepository,
                        ReflectionRepository reflectionRepository,
                        AssignmentRepository assignmentRepository) {

                this.openAIService = openAIService;
                this.openAIExternalService = openAIExternalService;
                this.courseContentRepository = courseContentRepository;
                this.userContentRepository = userContentRepository;
                this.reflectionRepository = reflectionRepository;
                this.assignmentRepository = assignmentRepository;
        }

        private static final Logger log = LoggerFactory.getLogger(SessionGenerator.class);

        private final ObjectMapper objectMapper = new ObjectMapper();

        /**
         * Fetch all the course content, user content, user reflections and course
         * assignments to be summarised ready to return a study
         * session plan
         * 
         * @param request - StudySessionGenerationDto.AiGenerationResponse the course
         *                Id, user Id, duration, energy and end goal.
         * @return - A study plan including what files are suggessted to view.
         */
        public ResponseEntity<StudySessionGenerationDto.AIGenerationResponse> generateSessionSuggestion(
                        @RequestBody StudySessionDto.GenerateSessionRequest request) {
                System.out.println("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA\n\n\njhasgfjlsahgflisaghfjhasgf");
                List<CourseContent> courseContent = courseContentRepository.findAllCourseById(request.getCourseId());
                List<UserContent> userContent = userContentRepository.findByUserIDAndCourseId(request.getUserId(),
                                request.getCourseId());
                List<Reflection> reflection = reflectionRepository
                                .findByUserUserIdOrderByCreatedAtDesc(request.getUserId());
                List<Assignment> courseAssignments = assignmentRepository.findAllByCourseId(request.getCourseId());

                List<String> s3Keys = Stream.concat(
                                courseContent.stream().map(CourseContent::getS3Key),
                                userContent.stream().map(UserContent::getS3Key)).toList();

                // Apply CompletableFutures to resolve long generation time (Performance
                // increase)
                CompletableFuture<String> fileFuture = CompletableFuture
                                .supplyAsync(() -> openAIService.fileHandlingSummaries(s3Keys));
                CompletableFuture<String> reflectionFuture = CompletableFuture
                                .supplyAsync(() -> openAIService.reflectionSummary(reflection));
                CompletableFuture<String> assignmentFuture = CompletableFuture
                                .supplyAsync(() -> openAIService.assignmentSummary(courseAssignments).replace("%",
                                                "%%"));

                // AI response cleaning preparing for JSON format through objectMapper
                String fileSummaries = fileFuture.join();
                String reflectionSummaries = reflectionFuture.join();
                String assignmentSummaries = assignmentFuture.join();

                String prompt = """
                                You are a study assistant tool helping a student plan their study session.

                                STUDENT PREFERENCES:
                                - Total duration: %d minutes (do not exceed this)
                                - Energy level: %s
                                - Goal: %s

                                STUDENT ASSIGNMENTS (Some assignments may have already been completed if todays date is past the due date):
                                - Assignment Summaries: %s

                                AVAILABLE ACTIVITY TYPES (use only these for the activity field):
                                - Read/skim notes
                                - Summarise notes
                                - Flashcards
                                - Review mistakes
                                - Practice questions
                                - Watch lecture/video
                                - Assignment tasks
                                - Break/reset

                                INSTRUCTIONS:
                                - Each document provided is prefixed with FILE_KEY and FILE_NAME
                                - The FILE KEY REFERENCE section above lists the EXACT keys you must use
                                - The 'key' field MUST exactly match one of the FILE_KEYs listed in FILE KEY REFERENCE
                                - If no file is associated with a task, set key to null
                                - Do not alter, shorten, or reconstruct the key in any way
                                - NEVER use just the filename as the key - always use the full FILE_KEY
                                - Two files may share the same FILE_NAME - always use the FILE_KEY to distinguish them
                                - The FILE KEY REFERENCE section lists every file with its exact FILE_KEY
                                - Cross reference FILE 1, FILE 2 etc. with the FILE KEY REFERENCE to get the correct key
                                - NEVER guess or reuse a key from another file
                                - Do not modify, shorten, or paraphrase the FILE_KEY
                                - Each task should have a single sentence under notes
                                - Total duration of all tasks must not exceed %d minutes
                                - Return ONLY raw JSON, no markdown, no backticks
                                - Suggest a date for this study session to be completed.

                                RESPONSE FORMAT:
                                %s
                                """
                                .formatted(
                                                request.getDuration(),
                                                request.getEnergy(),
                                                request.getGoal(),
                                                assignmentSummaries,
                                                request.getDuration(),
                                                SESSION_SUGGESTION_FORMAT);

                String combinedSummaries = "File Summaries: \n" + fileSummaries + "reflection Summaries: \n"
                                + reflectionSummaries;

                if (fileSummaries == null && reflectionSummaries == null) {
                        log.error("Generate Session AI Error: NULL Response from fileHandling");
                        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
                }

                String basicResponse = openAIExternalService.formattedQueryAssistant(combinedSummaries, prompt);

                String cleanedResponse = basicResponse.replace("```json", "").replace("```", "").trim();

                try {
                        List<StudySessionGenerationDto.StudySessionItem> sessions;

                        if (cleanedResponse.startsWith("[")) {
                                sessions = objectMapper.readValue(
                                                cleanedResponse,
                                                objectMapper.getTypeFactory().constructCollectionType(
                                                                List.class,
                                                                StudySessionGenerationDto.StudySessionItem.class));
                        } else {
                                StudySessionGenerationDto.AIGenerationResponse wrapped = objectMapper.readValue(
                                                cleanedResponse,
                                                StudySessionGenerationDto.AIGenerationResponse.class);
                                sessions = wrapped.getSessionItems();
                        }

                        StudySessionGenerationDto.AIGenerationResponse response = new StudySessionGenerationDto.AIGenerationResponse();
                        response.setSessionItems(sessions);

                        return new ResponseEntity<>(response, HttpStatus.OK);
                } catch (Exception e) {
                        log.error("Generate Session AI Error: ", e.getMessage());
                        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
                }
        }

}