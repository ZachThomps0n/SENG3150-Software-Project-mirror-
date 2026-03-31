package com.project.software_project.infrastructure.openAI;

import java.util.List;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.entities.CourseContent;
import com.project.software_project.entities.Reflection;
import com.project.software_project.entities.UserContent;
import com.project.software_project.infrastructure.openAI.dtos.StudySessionGenerationDto;
import com.project.software_project.repositories.CourseContentRepository;
import com.project.software_project.repositories.ReflectionRepository;
import com.project.software_project.repositories.UserContentRepository;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class SessionGenerator {

    private final String SESSION_SUGGESTION_FORMAT = "The make sure the response  JSON format has only " +
    "Task activity, e.g. Read/skim notes, Practice Questions, etc., notes for the task, and duration for each task as a pair." +
    "[{activity: null, notes: null, duration: 6, key: <s3 key provided for the specific file>, fileName: <file name> }, {...}]. " + 
    "This is an example and fill with the values you see fit. " +
    "Make sure the total duration does not pass the total duration the user has requested. JUST RAW JSON.";
    
    @Autowired
    private OpenAIService openAIService;

    @Autowired
    private CourseContentRepository courseContentRepository;

    @Autowired
    private UserContentRepository userContentRepository;

    @Autowired
    private ReflectionRepository reflectionRepository;

    private static final Logger log = LoggerFactory.getLogger(SessionGenerator.class);

    private final ObjectMapper objectMapper = new ObjectMapper();


    public ResponseEntity<StudySessionGenerationDto.AIGenerationResponse> generateSessionSuggestion(@RequestBody StudySessionDto.GenerateSessionRequest request) {

        List<CourseContent> courseContent = courseContentRepository.findAllCourseById(request.getCourseId());
        List<UserContent> userContent = userContentRepository.findByUserIDAndCourseId(request.getUserId(), request.getCourseId());
        List<Reflection> reflection = reflectionRepository.findByUserUserIdOrderByCreatedAtDesc(request.getUserId());

        List<String> s3Keys = Stream.concat(
            courseContent.stream().map(CourseContent::getS3Key),
            userContent.stream().map(UserContent::getS3Key)
        ).toList();

        String prompt = "You are a study assistant tool." +
        "Each document you have been provided with contains the files FILE_KEY (s3 key)" +
        "When you suggest study material, reference the exact FILE_KEY. " +
        "You are to help the user plan their study sessions based on their course content " + 
        "and personal notes for that course. The user wahts the duration of the study session to be" + request.getDuration() +
        " , the energy levels required: " + request.getEnergy() + " and the goal is to: " + request.getGoal() +
        "You will have the heading as some 'Activity Key" + "Read/skim notes"
        + "Summarise notes"
        + "Flashcards"
        + "Review mistakes"
        + "Practice questions"
        + "Watch lecture/video"
        + "Assignment tasks"
        + "Break/reset"
        + "You are to return a response in JSON based on this format, include a single sentence under notes: " + 
        SESSION_SUGGESTION_FORMAT;


        //AI response cleaning preparing for JSON format through objectMapper
        String fileSummaries = openAIService.fileHandlingSummaries(s3Keys);
        String reflectionSummaries = openAIService.reflectionSummary(reflection);

        String combinedSummaries = "File Summaries: \n" + fileSummaries + "reflection Summaries: \n"  + reflectionSummaries;

        // String basicResponse = openAIService.fileHandling(s3Keys, prompt);
        if (fileSummaries == null && reflectionSummaries == null) {
            log.error("Generate Session AI Error: NULL Response from fileHandling");
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        String basicResponse = openAIService.formattedQueryAssistant(combinedSummaries, prompt);

        String cleanedResponse = basicResponse.replace("```json", "").replace("```", "").trim();
        System.out.println(cleanedResponse);
        try {
            List<StudySessionGenerationDto.StudySessionItem> sessions = objectMapper.readValue(
                cleanedResponse,
                objectMapper.getTypeFactory().constructCollectionType(
                    List.class,
                    StudySessionGenerationDto.StudySessionItem.class
                )
            );

            StudySessionGenerationDto.AIGenerationResponse response = new StudySessionGenerationDto.AIGenerationResponse();
            response.setSessionItems(sessions);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Generate Session AI Error: ", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }     
    }

}
