package com.project.software_project.infrastructure.canvas;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResponseExtractor;
import org.springframework.web.client.RestTemplate;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.HttpMethod;

import com.project.software_project.infrastructure.canvas.dtos.CanvasAssessmentsDto;
import com.project.software_project.infrastructure.canvas.dtos.CanvasEnrollmentDto;
import com.project.software_project.infrastructure.canvas.dtos.CanvasFilesDto;

@Service
public class CanvasExternalAccessService {

    @Autowired
    private RestTemplate restTemplate;

    private static final Logger log = LoggerFactory.getLogger(CanvasService.class);

    private String TOKEN = System.getProperty("CANVAS_ACCESS_TOKEN");

    // Local hosted version of docker (TO BE CHANGED IF HOSTED ELSEWHERE) (Zach's
    // machine only currently)
    private String BASE_URL = "http://canvas.docker";

    public CanvasAssessmentsDto[] fetchCourseAssessments(String courseID) {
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
                    CanvasAssessmentsDto[].class);

            return response.getBody();
        } catch (Exception e) {
            log.error("Canvas External Access API Error (Course Assessments): ", e);
        }

        return null;
    }

    public CanvasFilesDto[] fetchCourseFiles(String courseID) {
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
                    CanvasFilesDto[].class);
            return response.getBody();
        } catch (Exception e) {
            log.error("Canvas External Access API Error (Course Files): ", e);
        }

        return null;
    }

    public CanvasEnrollmentDto[] fetchCourseEnrollments(String courseID) {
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
                    CanvasEnrollmentDto[].class);
            return response.getBody();
        } catch (Exception e) {
            log.error("Canvas External Access API Error (Course Enrollments): ", e);
        }

        return null;
    }

    // This method has been written to suit a dev envrionment, we should later
    // explain this if question
    // The reason for the change is a DNS mismatch between the docker container and
    // our local web_server
    // In theory this would be simpliar in a live system.
    public <T> T downloadCourseFile(String url, ResponseExtractor<T> responseExtractor) {
        return restTemplate.execute(url, HttpMethod.GET, request -> {
            request.getHeaders().setBearerAuth(TOKEN);
            request.getHeaders().setAccept(List.of(MediaType.APPLICATION_OCTET_STREAM, MediaType.ALL));
        }, response -> {
            return responseExtractor.extractData(response);
        });
    }

}
