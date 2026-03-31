package com.project.software_project.service;

import java.util.UUID;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
<<<<<<< HEAD
// import org.springframework.cglib.core.Local;
=======
>>>>>>> 8adfeb7 (Generic blob retrieval, and css background touchups)
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import com.project.software_project.dtos.FileDto;
import com.project.software_project.entities.Course;
import com.project.software_project.entities.CourseContent;
import com.project.software_project.entities.User;
import com.project.software_project.entities.UserContent;
import com.project.software_project.repositories.CourseContentRepository;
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

   //@Autowired
     //private  UserContentRepository userContentRepository;

    @Autowired
    private UserContentRepository userContentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseContentRepository courseContentRepository;

    @Autowired
    private S3Service s3Service;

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

    public ResponseEntity<FileDto.RetrieveResponse> retrieveUserFile(@RequestBody FileDto.RetrieveRequest request, HttpServletResponse response) {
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

    public ResponseEntity<FileDto.RetrieveResponse> retrieveCourseFile(@RequestBody FileDto.RetrieveRequest request, HttpServletResponse response) {
        FileDto.RetrieveResponse fileResponse = new FileDto.RetrieveResponse();

        if(request.getKey() == null) {
            return new ResponseEntity<>(fileResponse, HttpStatus.NOT_ACCEPTABLE);
        }
        String key = request.getKey();

        CourseContent cContent = getCourseContentByS3Key(key);

        if(cContent == null || cContent.getContentType() == null) {
            return new ResponseEntity<>(fileResponse, HttpStatus.NOT_ACCEPTABLE);
        }

        String presignedURL = s3Service.generateGetURL(bucket, key);

        fileResponse.setPresignedURL(presignedURL);
        fileResponse.setContentType(cContent.getContentType());
        
        return new ResponseEntity<>(fileResponse, HttpStatus.OK);
    }

        public ResponseEntity<FileDto.RetrieveResponse> retrieveUnkownFile(@RequestBody FileDto.RetrieveRequest request, HttpServletResponse response) {
        FileDto.RetrieveResponse fileResponse = new FileDto.RetrieveResponse();

        if(request.getKey() == null) {
            return new ResponseEntity<>(fileResponse, HttpStatus.NOT_ACCEPTABLE);
        }
        String key = request.getKey();

        CourseContent cContent = getCourseContentByS3Key(key);

        UserContent uContent = getUserContentByS3Key(key);
        
        String contentType;

        if (cContent != null) {
            contentType = cContent.getContentType();
        } else if (uContent != null) {
            contentType = uContent.getContentType();
        } else {
            // Key doesn't exist in either table
            return new ResponseEntity<>(fileResponse, HttpStatus.NOT_FOUND);
        }
        
        String presignedURL = s3Service.generateGetURL(bucket, key);

        fileResponse.setPresignedURL(presignedURL);
        fileResponse.setContentType(contentType);
        
        return new ResponseEntity<>(fileResponse, HttpStatus.OK);
    }

    public ResponseEntity<FileDto.RetrieveAllUsersResponse> retrieveAllUserFiles(@RequestBody FileDto.RetrieveAllRequest request, HttpServletResponse response) {
        FileDto.RetrieveAllUsersResponse fileResponse = new FileDto.RetrieveAllUsersResponse();

        List<UserContent> allUserContent = getAllUserContentByUserID(request.getId());

        fileResponse.setUsersContent(allUserContent);

        if(allUserContent.isEmpty()) {
            log.error("FAILED user file request");
            return new ResponseEntity<>(fileResponse, HttpStatus.BAD_REQUEST);
        }


        return new ResponseEntity<>(fileResponse, HttpStatus.OK);
    }

    public ResponseEntity<FileDto.RetrieveAllCourseResponse> retrieveAllCourseFiles(@RequestBody FileDto.RetrieveAllRequest request, HttpServletResponse response) {
        FileDto.RetrieveAllCourseResponse fileResponse = new FileDto.RetrieveAllCourseResponse();
        System.out.println(request);
        List<CourseContent> allCourseContent = getAllCourseContentByCourseID(request.getId());

        fileResponse.setCourseContent(allCourseContent);

        return new ResponseEntity<>(fileResponse, HttpStatus.OK);
    }
    
    public ResponseEntity<?> deleteUserFile(@RequestBody FileDto.ModifyRequest request, HttpServletResponse respone) {
        if(request.getKey() == null) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request");  
        }

        UserContent selectedFile = getUserContentByS3Key(request.getKey());
        userContentRepository.deleteById(selectedFile.getUser_content_id());

        return s3Service.removeObject(request.getKey()) ? ResponseEntity.status(HttpStatus.OK).body("Deleted Object") 
        : ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request");   
    }

    public ResponseEntity<?> renameUserFile(@RequestBody FileDto.ModifyRequest request, HttpServletResponse response) {
        if(request.getKey() == null || request.getFileName() == null) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request");  
        }
        System.out.println(request);
        try {
            UserContent selectedFile = getUserContentByS3Key(request.getKey());

            selectedFile.setFileName(request.getFileName());

            userContentRepository.save(selectedFile);
            
            return ResponseEntity.status(HttpStatus.OK).body("File is renamed");
        } catch (Exception e) {
            log.error("Rename user file error: ", e);
            ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request");  
        }

        return ResponseEntity.status(HttpStatus.OK).body("File is renamed");
    }

    public boolean checkDuplicateKey(String key) {
        Optional<UserContent> uContent = userContentRepository.findUserContentByS3Key(key);
            
        return uContent.isPresent() ? true : false;
    }

    public UserContent getUserContentByS3Key(String key) {
        return userContentRepository.findByS3Key(key);
    }

    public CourseContent getCourseContentByS3Key(String key) {
        return courseContentRepository.findByS3Key(key);
    }

    public List<UserContent> getAllUserContentByUserID(Long userId) {
        return userContentRepository.findByUserID(userId);
    }

    public List<CourseContent> getAllCourseContentByCourseID(Long courseId) {
        return courseContentRepository.findAllCourseById(courseId);
    }

    public void saveS3Key(String fileName, String contentType, Long size, String key, Course course) {
        UserContent uContent = new UserContent();
        User u = new User();
        try {

            u.setUserId(1L);
            uContent.setFileName(fileName);
            uContent.setUser(u);
            uContent.setContentType(contentType);
            uContent.setFileSize(size);
            uContent.setS3Key(key);
            uContent.setCourse(course);
            uContent.setCreatedAt(LocalDateTime.now());

            userContentRepository.save(uContent);
        } catch (Error e) {
            log.error("Exception in saving user content s3 key \n {}", key, e);
        }
    }
}
