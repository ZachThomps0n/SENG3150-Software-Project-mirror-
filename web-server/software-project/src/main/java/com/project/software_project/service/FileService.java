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

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;


@Service
@AllArgsConstructor
public class FileService {

    private static final Logger log = LoggerFactory.getLogger(FileService.class);

    @Autowired
    private final UserContentRepository userContentRepository;

    public ResponseEntity<?> uploadFile(@RequestBody FileDto.UploadRequest request, HttpServletResponse response) {
        String fileName = request.getFileName();
        String contentType = request.getContentType();
        long size = request.getSize();

        if (size > 1159767000) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("File is too big");
        }

        String key;

        //Add search feature to check if existing key exists
        do {
            key = UUID.randomUUID().toString() + "-" + fileName;
        } while(checkDuplicateKey(key));


        //INSERT KEY ONCE CHECKED
        saveS3Key(fileName, contentType, size, key);

        return ResponseEntity.ok("valid");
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
