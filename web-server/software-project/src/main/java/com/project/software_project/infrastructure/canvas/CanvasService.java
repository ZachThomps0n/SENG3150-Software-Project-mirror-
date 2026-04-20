package com.project.software_project.infrastructure.canvas;

import java.net.URI;
import java.net.http.HttpClient;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.HttpMethod;

import org.springframework.web.client.ResponseExtractor;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class CanvasService {

    @Autowired
    private RestTemplate restTemplate;


    private static final Logger log = LoggerFactory.getLogger(CanvasService.class);
    
    private String TOKEN = System.getProperty("CANVAS_ACCESS_TOKEN");

    //Local hosted version of docker (TO BE CHANGED IF HOSTED ELSEWHERE) (Zach's machine only currently)
    private String BASE_URL = "http://canvas.docker"; 

    //Get all the 
    // public void listCourses() {
    //     try {
    //         String url = BASE_URL + "/api/v1/courses";
    //         HttpClient client = HttpClient.newHttpClient();
    
    //         HttpRequest request = HttpRequest.newBuilder()
    //             .uri(URI.create(url))
    //             .header("Authorization", "Bearer " + TOKEN)
    //             .header("Accept", "application/json")
    //             .GET()
    //             .build();
    
    //         HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                   
    //         if (response.statusCode() != 200) {
    //             log.error("Canvas API Error: " + response.statusCode());
    //         }
    //     } catch (Exception e) {
    //         log.error("Canvas API Error: ", e);
    //     }
    // }


    // public void getCourseAssignments(String courseID) {
    //     try {
    //         String url = BASE_URL + "/api/v1/courses/" + courseID + "/assignments";
    //         HttpClient client = HttpClient.newHttpClient();
    
    //         HttpRequest request = HttpRequest.newBuilder()
    //             .uri(URI.create(url))
    //             .header("Authorization", "Bearer " + TOKEN)
    //             .header("Accept", "application/json")
    //             .GET()
    //             .build();
    
    //         HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                   
    //         if (response.statusCode() != 200) {
    //             log.error("Canvas API Error: " + response.statusCode());
    //         }
    //     } catch (Exception e) {
    //         log.error("Canvas API Error: ", e);
    //     }
    // }

    /**
     * Fetch all the assessments from a course from Canvas API
     * @param courseID - Course id to be targeted.
     * @return - List of Canvas Assessments Dto (based on API docs format)
     */
    public List<CanvasAssessmentsDto> ListCourseAssessments(String courseID) {
        try {
            String url = BASE_URL + "/api/v1/courses/" + courseID + "/assignments";

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(TOKEN);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<CanvasAssessmentsDto[]> response = restTemplate.exchange(
                url, 
                HttpMethod.GET,
                entity,
                CanvasAssessmentsDto[].class
            );
                        
            return Arrays.stream(response.getBody())
                .map(dto -> {
                    CanvasAssessmentsDto ca = new CanvasAssessmentsDto();

                    ca.setId(dto.getId());
                    ca.setAssignmentId(dto.getId());
                    ca.setDueDate(dto.getDueDate());
                    ca.setLockAt(dto.getLockAt());
                    ca.setUnlockAt(dto.getUnlockAt());
                    ca.setName(dto.getName());
                    ca.setGradingType(dto.getGradingType());
                    ca.setPointsPossible(dto.getPointsPossible());
                    ca.setCreatedAt(dto.getCreatedAt());
                    ca.setUpdatedAt(dto.getUpdatedAt());


                    return ca;
                })
                .collect(Collectors.toList());


        } catch (Exception e) {
            log.error("Canvas API Error (Course Assessments): ", e);
        }
        
        
        return null;
    }

    /**
     * Fetch all the course files from a course from Canvas API
     * @param courseID - Course id to be targeted.
     * @return - List of Canvas Files Dto (based on API docs format)
     */
    public List<CanvasFilesDto> ListCourseFiles(String courseID) {
        try {
            String url = BASE_URL + "/api/v1/courses/" + courseID + "/files";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(TOKEN);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<CanvasFilesDto[]> response = restTemplate.exchange(
                url, 
                HttpMethod.GET,
                entity,
                CanvasFilesDto[].class
            );

            return Arrays.stream(response.getBody())
                .map(dto -> {
                    CanvasFilesDto cf = new CanvasFilesDto();

                    cf.setId(dto.getId());
                    cf.setContentType(dto.getContentType());
                    cf.setDisplayName(dto.getDisplayName());
                    cf.setFilename(dto.getFilename());
                    cf.setCreatedAt(dto.getCreatedAt());
                    cf.setSize(dto.getSize());
                    cf.setFolderId(dto.getFolderId());
                    cf.setUploadStatus(dto.getUploadStatus());
                    cf.setUrl(dto.getUrl());
                    cf.setUpdatedAt(dto.getUpdatedAt());
                    cf.setMimeClass(dto.getMimeClass());
                    return cf;
                })
                .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Canvas API Error: ", e);
        }

        return null;
    }

    /**
     * PROTOTYPE - USE for MVP only, this should be altered if properly integrated using
     * okta or another method that was spoken about with Dr. Mark Wallis.
     * 
     * Fetch all the current enrollments from Canvas API
     * @param courseID - Course id to be targeted.
     * @return - List of Canvas Enrollment Dto (based on API docs format)
     */
    public List<CanvasEnrollmentDto> ListCourseEnrollments(String courseID) {
        try {
            String url = BASE_URL + "/api/v1/courses/" + courseID + "/enrollments?include[]=email";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(TOKEN);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<CanvasEnrollmentDto[]> response = restTemplate.exchange(
                url, 
                HttpMethod.GET,
                entity,
                CanvasEnrollmentDto[].class
            );

            return Arrays.stream(response.getBody())
                .map(dto -> {
                    CanvasEnrollmentDto ce = new CanvasEnrollmentDto();
                    ce.setId(dto.getId());
                    ce.setCourseId(dto.getCourseId());
                    ce.setUserId(dto.getUserId());
                    ce.setType(dto.getType());
                    ce.setUser(dto.getUser());
                    ce.setEnrollment_state(dto.getEnrollment_state());
                    ce.setUpdatedAt(dto.getUpdatedAt());
                    ce.setCreatedAt(dto.getCreatedAt());

                    return ce;
                })
                .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Canvas API Error: ", e);
        }

        return null;
    }


    //This method has been written to suit a dev envrionment, we should later explain this if question
    //The reason for the change is a DNS mismatch between the docker container and our local web_server
    //In theory this would be simpliar in a live system.
    public <T> T downloadCourseFile(String url, ResponseExtractor<T> responseExtractor) {
        return restTemplate.execute(url, HttpMethod.GET, request -> {
            request.getHeaders().setBearerAuth(TOKEN);
            request.getHeaders().setAccept(List.of(MediaType.APPLICATION_OCTET_STREAM, MediaType.ALL));
        }, response -> {
            return responseExtractor.extractData(response);
        });
    }
}
