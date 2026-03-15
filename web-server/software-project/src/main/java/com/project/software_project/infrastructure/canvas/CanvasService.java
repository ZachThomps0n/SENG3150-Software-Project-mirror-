package com.project.software_project.infrastructure.canvas;

import org.springframework.core.io.Resource;

import java.io.InputStream;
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
import org.springframework.http.client.ClientHttpResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResponseExtractor;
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
    private String BASE_URL = "http://canvas.docker";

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


            Course course = courseRepository.getReferenceById(Long.parseLong(courseID));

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

                    // CourseContent c = new CourseContent();
                    // c.setCourse(course);
                    // c.setDisplayName(dto.getDisplayName());
                    // c.setFileName(dto.getFilename());
                    // c.setContentType(dto.getContentType());
                    // c.setFileSize(dto.getSize());
                    // c.setCanvas_id(dto.getId());
                    // c.setUpdatedAt(dto.getUpdatedAt().toLocalDateTime());
                    // return c;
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
            System.out.println(url);
            // if (response.getStatusCode().is3xxRedirection()) {
            //     String redirectURL = response.getHeaders().getLocation().toString();
            //     System.out.println(redirectURL);
            //     String fixedURL = redirectURL.replace("canvas.docker", "127.0.0.1:3000");

            //     System.out.println("Reidrecting " + url + " to " + fixedURL);

            //     return downloadCourseFile(fixedURL, responseExtractor);
            // }

            return responseExtractor.extractData(response);
        });
    }
}
