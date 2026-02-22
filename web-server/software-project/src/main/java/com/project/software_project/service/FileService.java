package com.project.software_project.service;

import java.util.UUID;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.project.software_project.dtos.FileDto;
import com.project.software_project.entities.User;
import com.project.software_project.entities.UserContent;
import com.project.software_project.repositories.UserContentRepository;
import com.project.software_project.infrastructure.storage.s3.S3Service;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;


@Service
@AllArgsConstructor
public class FileService {

    private static final Logger log = LoggerFactory.getLogger(FileService.class);

    private final String bucket = System.getProperty("AWS_BUCKET");

    @Autowired
    private final UserContentRepository userContentRepository;

    @Autowired
    private final S3Service s3Service;

    public ResponseEntity<FileDto.UploadResponse> uploadFile(@RequestBody FileDto.UploadRequest request, HttpServletResponse response) {
        FileDto.UploadResponse fileResponse = new FileDto.UploadResponse();

        
        String fileName = request.getFileName();
        String contentType = request.getContentType();
        long size = request.getSize();

        if (size > 1159767000) {
            return new ResponseEntity<>(fileResponse, HttpStatus.NOT_ACCEPTABLE);
        }

        String key;

        //Add search feature to check if existing key exists
        do {
            key = UUID.randomUUID().toString() + "-" + fileName;
            // key = key.replace(" ", "%20");
        } while(checkDuplicateKey(key));




        
        String uploadURL = s3Service.generateURL(bucket, key, contentType);
        
        System.out.println("S3 Key: " + key);
System.out.println("Upload URL: " + uploadURL);
System.out.println("Content-Type: " + contentType);
        
        fileResponse.setKey(key);
        fileResponse.setUploadURL(uploadURL);
        
        //Insert key once checked for duplicates
        saveS3Key(fileName, contentType, size, key);
        
        return new ResponseEntity<>(fileResponse, HttpStatus.OK);
    }

    public boolean checkDuplicateKey(String key) {
        Optional<UserContent> uContent = userContentRepository.findUserContentByS3Key(key);
            
        return uContent.isPresent() ? true : false;
        // return false;
    }

    public void saveS3Key(String fileName, String contentType, long size, String key) {
        UserContent uContent = new UserContent();
        User u = new User();
        try {

            u.setUser_id(1L);
            uContent.setFileName(fileName);
            uContent.setUser(u);
            uContent.setContentType(contentType);
            uContent.setFileSize(size);
            uContent.setS3Key(key);

            userContentRepository.save(uContent);
        } catch (Error e) {
            log.error("Exception in saving user content s3 key \n {}", key, e);
        }
    }
}
