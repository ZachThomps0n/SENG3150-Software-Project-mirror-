package com.project.software_project.dtos;

import lombok.Data;

public class FileDto {

    @Data
    public static class UploadRequest {
        private String fileName;
        private String contentType;
        private long size;
    }

    @Data 
    public static class UploadResponse {
        private String key;
        private String uploadURL;
    }
}
