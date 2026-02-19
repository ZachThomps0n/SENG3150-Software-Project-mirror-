package com.project.software_project.service;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.project.software_project.dtos.FileDto;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;


@Service
@AllArgsConstructor
public class FileService {
    public ResponseEntity<?> uploadFile(@RequestBody FileDto.UploadRequest request, HttpServletResponse response) {
        String fileName = request.getFileName();
        String contentType = request.getContentType();
        long size = request.getSize();

        if (size > 1159767000) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("File is too big");
        }

        String key = UUID.randomUUID().toString() + "-" + fileName;

        System.out.println("Key: " + key);
        return ResponseEntity.ok("valid");
    }
}
