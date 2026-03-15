package com.project.software_project.infrastructure.storage.s3;

// import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

// import java.nio.file.Files;
//import java.nio.file.Path;
// import java.nio.file.Paths;

import com.project.software_project.interfaces.FileStoragePort;

@Service
public class S3StorageAdapter implements FileStoragePort{
    
    // private final S3Client S3Client;
    // private final S3Presigner presigner
// S3Client S3Client, S3Presigner presigner

    public S3StorageAdapter() {

    }

    @Override
    public String generateUploadURL(String key) {


        return "";
    }

    @Override
    public String generateDownloadURL(String key) {

        return "";
    }

    @Override
    public void delete(String key) {

    }
}
