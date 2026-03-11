package com.project.software_project.infrastructure.canvas;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CanvasFilesDto {
        private Long id;

    @JsonProperty("content-type") // Matches the dash in JSON
    private String contentType;

    @JsonProperty("display_name")
    private String displayName;

    private String filename;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    private Long size;

    @JsonProperty("folder_id")
    private Long folderId;

    @JsonProperty("upload_status")
    private String uploadStatus;

    private String url;

    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt;

    @JsonProperty("modified_at")
    private OffsetDateTime modifiedAt;

    private boolean locked;

    private boolean hidden;

    @JsonProperty("mime_class")
    private String mimeClass;
}
