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

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.project.software_project.entities.Course;
import com.project.software_project.entities.CourseContent;
import com.project.software_project.repositories.CourseRepository;

@Service
public class CanvasService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CourseRepository courseRepository;

    private static final Logger log = LoggerFactory.getLogger(CanvasService.class);
    
    private String TOKEN = System.getProperty("CANVAS_ACCESS_TOKEN");
    private String BASE_URL = "http://localhost:3000";

    public void ListCourses() {
        try {
            String url = BASE_URL + "/api/v1/courses";
            HttpClient client = HttpClient.newHttpClient();
    
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + TOKEN)
                .header("Accept", "application/json")
                .GET()
                .build();
    
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                   
            if (response.statusCode() == 200) {
                System.out.println("JSON Response: " + response.body());
            } else {
                log.error("Canvas API Error: " + response.statusCode());
                System.err.println("Error: " + response.statusCode());
            }
        } catch (Exception e) {
            log.error("Canvas API Error: ", e);
        }
    }

    public void GetCourseAssignments(String courseID) {
        try {
            // courseID = "1";
            String url = BASE_URL + "/api/v1/courses/" + courseID + "/assignments";
            HttpClient client = HttpClient.newHttpClient();
    
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + TOKEN)
                .header("Accept", "application/json")
                .GET()
                .build();
    
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                   
            if (response.statusCode() == 200) {
                System.out.println("JSON Response: " + response.body());
            } else {
                log.error("Canvas API Error: " + response.statusCode());
                System.err.println("Error: " + response.statusCode());
            }
        } catch (Exception e) {
            log.error("Canvas API Error: ", e);
        }
    }

    public List<CourseContent> ListCourseFiles(String courseID) {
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


            Course course = courseRepository.getReferenceById(Long.parseLong(courseID));

            return Arrays.stream(response.getBody())
                .map(dto -> {
                    CourseContent c = new CourseContent();
                    c.setCourse(course);
                    c.setDisplayName(dto.getDisplayName());
                    c.setFileName(dto.getFilename());
                    c.setContentType(dto.getContentType());
                    c.setFileSize(dto.getSize());
                    c.setCanvas_id(dto.getId());
                    c.setUpdatedAt(dto.getUpdatedAt().toLocalDateTime());
                    return c;
                })
                .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Canvas API Error: ", e);
        }

        return null;
    }
}
