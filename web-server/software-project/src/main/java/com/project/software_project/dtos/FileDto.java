package com.project.software_project.dtos;

import java.util.List;

import com.project.software_project.entities.CourseContent;
import com.project.software_project.entities.UserContent;

import lombok.Data;

public class FileDto {

    @Data 
    public static class RetrieveAllRequest {
        private Long id;
    }

    @Data 
    public static class RetrieveAllUsersResponse {
        List<UserContent> usersContent;
    }

    @Data 
    public static class RetrieveAllCourseResponse {
        List<CourseContent> courseContent;
    }

    @Data
    public static class UploadRequest {
        private String fileName;
        private String contentType;
        private long size;
        private Long courseID;
    }

    @Data 
    public static class UploadResponse {
        private String key;
        private String uploadURL;
    }

    @Data
    public static class RetrieveRequest {
        private String key;
        private String fileName;
    }

    @Data
    public static class RetrieveResponse {
        private String contentType;
        private String presignedURL;
    }

    @Data
    public static class retrieveAllUsersCourseFilesRequest {
        private Long courseID;
        private Long studentID;
    }

    @Data
    public static class retrieveAllUsersCourseFilesResponse {
        private List<UserContent> userContent;
        private List<String> coursesContent; //to do: some return from canvas API 
    }

    @Data
    public static class ModifyRequest {
        private String key;
        private String fileName;
    }

}
