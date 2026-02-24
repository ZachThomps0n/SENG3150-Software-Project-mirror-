package com.project.software_project.interfaces;

public interface FileStoragePort {
    String generateUploadURL(String key);

    String generateDownloadURL(String key);

    void delete(String key);
}
