package com.project.software_project.service;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import com.project.software_project.dtos.FileDto;
import com.project.software_project.entities.Course;
// import com.project.software_project.dtos.UserContentProjection;
import com.project.software_project.entities.User;
import com.project.software_project.entities.UserContent;
import com.project.software_project.repositories.CourseRepository;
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
    private final CourseRepository courseRepository;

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

        do {
            key = UUID.randomUUID().toString() + "-" + fileName;
        } while(checkDuplicateKey(key));

        String uploadURL = s3Service.generatePutURL(bucket, key, contentType);
        
        fileResponse.setKey(key);
        fileResponse.setUploadURL(uploadURL);

        Course c = courseRepository.findById(request.getCourseID()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course Not Found"));

        saveS3Key(fileName, contentType, size, key, c);
        
        return new ResponseEntity<>(fileResponse, HttpStatus.OK);
    }

    public ResponseEntity<FileDto.RetrieveResponse> retrieveFile(@RequestBody FileDto.RetrieveRequest request, HttpServletResponse response) {
        FileDto.RetrieveResponse fileResponse = new FileDto.RetrieveResponse();

        if(request.getKey() == null) {
            return new ResponseEntity<>(fileResponse, HttpStatus.NOT_ACCEPTABLE);
        }
        String key = request.getKey();

        UserContent uContent = getUserContentByS3Key(key);

        if(uContent == null || uContent.getContentType() == null) {
            return new ResponseEntity<>(fileResponse, HttpStatus.NOT_ACCEPTABLE);
        }

        String presignedURL = s3Service.generateGetURL(bucket, key);

        fileResponse.setPresignedURL(presignedURL);
        fileResponse.setContentType(uContent.getContentType());
        
        return new ResponseEntity<>(fileResponse, HttpStatus.OK);
    }

    public ResponseEntity<FileDto.RetrieveAllResponse> retrieveAllFiles(@RequestBody FileDto.RetrieveAllRequest request, HttpServletResponse response) {
        FileDto.RetrieveAllResponse fileResponse = new FileDto.RetrieveAllResponse();

        List<UserContent> allUserContent = getAllUserContentByUserID(request.getUserId());
        System.out.println(allUserContent.getFirst().getCourse());
        fileResponse.setUsersContent(allUserContent);

        return new ResponseEntity<>(fileResponse, HttpStatus.OK);
    }

    public boolean checkDuplicateKey(String key) {
        Optional<UserContent> uContent = userContentRepository.findUserContentByS3Key(key);
            
        return uContent.isPresent() ? true : false;
    }

    public UserContent getUserContentByS3Key(String key) {
        return userContentRepository.findByS3Key(key);
    }

    public List<UserContent> getAllUserContentByUserID(Long userId) {
        return userContentRepository.findByUserID(userId);
    }

    public void saveS3Key(String fileName, String contentType, Long size, String key, Course course) {
        UserContent uContent = new UserContent();
        User u = new User();
        try {

            u.setUser_id(1L);
            uContent.setFileName(fileName);
            uContent.setUser(u);
            uContent.setContentType(contentType);
            uContent.setFileSize(size);
            uContent.setS3Key(key);
            uContent.setCourse(course);

            userContentRepository.save(uContent);
        } catch (Error e) {
            log.error("Exception in saving user content s3 key \n {}", key, e);
        }
    }
}
