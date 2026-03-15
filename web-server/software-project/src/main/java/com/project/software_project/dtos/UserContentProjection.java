package com.project.software_project.dtos;

import java.sql.Date;

public interface UserContentProjection {
    String getS3Key();
    String getFileName();
    String getFileSize();
    Date getCreatedAt();
}
