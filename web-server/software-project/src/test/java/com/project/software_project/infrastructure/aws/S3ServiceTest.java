package com.project.software_project.infrastructure.aws;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.project.software_project.infrastructure.storage.s3.S3Service;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectAclRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@ExtendWith(MockitoExtension.class)
public class S3ServiceTest {

    @Mock
    private S3Client s3Client;

    @Mock
    private S3Presigner presigner;

    private S3Service service;
    private String originalUserDir;

    @BeforeEach
    void setUp() {
        System.setProperty("AWS_BUCKET", "test-bucket");
        originalUserDir = System.getProperty("user.dir");
        service = new S3Service(s3Client, presigner, false); // built AFTER the property is set
    }

    @AfterEach
    void tearDown() {
        System.clearProperty("AWS_BUCKET");
        System.setProperty("user.dir", originalUserDir);
    }

    @Test
    void generatePutUrl_success() {
        PresignedPutObjectRequest presigned = mock(PresignedPutObjectRequest.class);
        try {
            when(presigned.url()).thenReturn(new URL("https://test-bucket.s3.amazonaws.com/file.pdf?sig=abc"));
            when(presigner.presignPutObject(any(PutObjectPresignRequest.class))).thenReturn(presigned);

            String url = service.generatePutURL("my-bucket", "uploads/file.pdf", "application/pdf");

            assertEquals("https://test-bucket.s3.amazonaws.com/file.pdf?sig=abc", url);

            ArgumentCaptor<PutObjectPresignRequest> captor = ArgumentCaptor.forClass(PutObjectPresignRequest.class);
            verify(presigner).presignPutObject(captor.capture());

            PutObjectPresignRequest req = captor.getValue();
            assertEquals(Duration.ofMinutes(200), req.signatureDuration());
            assertEquals("my-bucket", req.putObjectRequest().bucket());
            assertEquals("uploads/file.pdf", req.putObjectRequest().key());
            assertEquals("application/pdf", req.putObjectRequest().contentType());
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }
    }

    @Test
    void generateGetUrl_success() {
        PresignedGetObjectRequest presigned = mock(PresignedGetObjectRequest.class);
        try {
            when(presigned.url()).thenReturn(new URL("https://test-bucket.s3.amazonaws.com/file.pdf?sig=abc"));
            when(presigner.presignGetObject(any(GetObjectPresignRequest.class))).thenReturn(presigned);

            String url = service.generateGetURL("my-bucket", "uploads/file.pdf");

            assertEquals("https://test-bucket.s3.amazonaws.com/file.pdf?sig=abc", url);

            ArgumentCaptor<GetObjectPresignRequest> captor = ArgumentCaptor.forClass(GetObjectPresignRequest.class);

            verify(presigner).presignGetObject(captor.capture());

            GetObjectPresignRequest req = captor.getValue();
            assertEquals(Duration.ofMinutes(200), req.signatureDuration());
            assertEquals("my-bucket", req.getObjectRequest().bucket());
            assertEquals("uploads/file.pdf", req.getObjectRequest().key());
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }
    }

}
