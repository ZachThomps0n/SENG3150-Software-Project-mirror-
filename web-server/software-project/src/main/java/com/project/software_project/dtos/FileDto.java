package com.project.software_project.dtos;

import lombok.Data;

public class FileDto {

    @Data
    public static class UploadRequest {
        private String fileName;
        private String contentType;
        private long size;
    }
}
