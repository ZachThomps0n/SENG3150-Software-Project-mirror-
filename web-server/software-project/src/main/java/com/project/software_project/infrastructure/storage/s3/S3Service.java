package com.project.software_project.infrastructure.storage.s3;

import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;

import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.project.software_project.entities.CourseContent;
import com.project.software_project.service.FileService;

@Service
public class S3Service {

    private static final Logger log = LoggerFactory.getLogger(FileService.class);

    private final String bucket = System.getProperty("AWS_BUCKET");

    AwsBasicCredentials credentials = AwsBasicCredentials.create(
        System.getProperty("AWS_ACCESS_KEY"), 
        System.getProperty("AWS_SECRET_ACCESS_KEY"));

    private final S3Presigner presigner = S3Presigner.builder()
                    .region(Region.AP_SOUTHEAST_2)
                    .credentialsProvider(StaticCredentialsProvider.create(credentials))
                    .build();
    
    private final S3Client s3Client = S3Client.builder()
                    .region(Region.AP_SOUTHEAST_2)
                    .credentialsProvider(StaticCredentialsProvider.create(credentials))
                    .build();

    /**
     * Generate Pre-signed url for PUT requests
     * @param bucket -  The aws bucket
     * @param key - The object key from the DB
     * @param contentType - Content type specified, generally PDF
     * @return - Valid pre-signed URL
     */
    public String generatePutURL(String bucket, String key, String contentType) {
        PutObjectRequest objectRequest = PutObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .contentType(contentType)
            .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
            .signatureDuration(Duration.ofMinutes(200))
            .putObjectRequest(objectRequest)
            .build();

        return presigner.presignPutObject(presignRequest).url().toString();
    }

    /**
     * Generate Pre-signed url for GET requests
     * @param bucket -  The aws bucket
     * @param key - The object key from the DB
     * @return - Valid pre-signed URL
     */
    public String generateGetURL(String bucket, String key) {
        GetObjectRequest objectRequest = GetObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
            .signatureDuration(Duration.ofMinutes(200))
            .getObjectRequest(objectRequest)
            .build();

        return presigner.presignGetObject(presignRequest).url().toString();
    }

    //Used for OPEN AI Service
    /**
     * Get the object and store this in the temp directory.
     * @param key - File key (s3)
     * @return - Path of where the temp file is stored.
     */
    public Path getObject(String key) {
        try {
            Path tempDir = Path.of(
                System.getProperty("user.dir") + "/web-server/software-project/src/main/java/com/project/software_project/infrastructure/storage/s3/tempFiles",
             "s3-temp");

            Files.createDirectories(tempDir);

            Path tempFile = tempDir.resolve("openai-upload-a" + UUID.randomUUID() + ".pdf");
            Files.deleteIfExists(tempFile);

            GetObjectRequest object = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

            s3Client.getObject(object, tempFile);
            
            return tempFile;
        } catch (IOException e) {
            log.info("OPEN AI FILE FETCH: ", e);
            return null;
        }
    }

    /**
     * Used for internal usage (E.g. File syncing)
     * @param object - Course content object which holds information about the content
     * @param inputStream - The file being uploaded as an InputStream
     * @param key - The key generated from creating an object
     */
    public void putObject(CourseContent object, InputStream inputStream, String key) {
        PutObjectRequest putObjRequest = PutObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .contentType(object.getContentType())
            .contentLength(object.getFileSize())
            .build();

        s3Client.putObject(putObjRequest, RequestBody.fromInputStream(inputStream, object.getFileSize()));
    }

    /**
     * Remove a file from bucket
     * @param key - s3 key of the target
     * @return - True/False if succed or failed.s
     */
    public boolean removeObject(String key) {
        DeleteObjectRequest object = DeleteObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .build();

        try {
            s3Client.deleteObject(object);
            return true;
        } catch (Exception e) {
            log.error("Remove object error", e);
            return false;
        }   
    }
}
