package com.project.software_project.infrastructure.storage.s3;

import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;

import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.io.InputStream;
import java.time.Duration;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.project.software_project.entities.CourseContent;

@Service
public class S3Service {

    private final String bucket = System.getProperty("AWS_BUCKET");

    private final String secret_key = System.getProperty("AWS_SECRET_ACCESS_KEY");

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

    public void putObject(CourseContent object, InputStream inputStream, String key) {
        PutObjectRequest putObjRequest = PutObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .contentType(object.getContentType())
            .contentLength(object.getFileSize())
            .build();

        s3Client.putObject(putObjRequest, RequestBody.fromInputStream(inputStream, object.getFileSize()));
    }
}
