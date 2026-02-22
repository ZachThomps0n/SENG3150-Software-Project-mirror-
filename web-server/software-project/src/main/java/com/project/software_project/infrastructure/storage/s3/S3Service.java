package com.project.software_project.infrastructure.storage.s3;

import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;

import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;

import org.springframework.stereotype.Service;

@Service
public class S3Service {
    AwsBasicCredentials credentials = AwsBasicCredentials.create(
        System.getProperty("AWS_ACCESS_KEY"), 
        System.getProperty("AWS_SECRET_ACCESS_KEY"));

    private final S3Presigner presigner = S3Presigner.builder()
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
    public String generateURL(String bucket, String key, String contentType) {
        System.out.println(credentials + " " + System.getProperty("AWS_ACCESS_KEY"));
        PutObjectRequest objectRequest = PutObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .contentType(contentType)
            .build();
        System.out.println(objectRequest);
        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
            .signatureDuration(Duration.ofMinutes(200))
            .putObjectRequest(objectRequest)
            .build();

        return presigner.presignPutObject(presignRequest).url().toString();
    }
}
