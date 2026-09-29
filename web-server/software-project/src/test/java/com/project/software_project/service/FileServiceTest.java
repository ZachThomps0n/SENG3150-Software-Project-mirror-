package com.project.software_project.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.http.MediaType;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.software_project.dtos.FileDto;
import com.project.software_project.infrastructure.storage.s3.S3Service;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class FileServiceTest {

    @MockitoBean
    private S3Service s3Service;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FileService fileService;

    @Test
    void uploadFile_generatePresignedUrl() throws Exception {

        FileDto.UploadRequest request = new FileDto.UploadRequest();

        request.setFileName("week3.pdf");
        request.setContentType("application/pdf");
        request.setCourseID(2L);

        // FileDto.UploadResponse uploadResponse = new FileDto.UploadResponse();
        // uploadResponse.setKey("SENG3150/week3.pdf");
        // uploadResponse.setUploadURL("https://mock-s3-upload-url");

        // when(fileService.uploadFile(any(FileDto.UploadRequest.class), any()))
        // .thenReturn(ResponseEntity.ok(uploadResponse));
        when(s3Service.generatePutURL(any(), any(), any()))
                .thenReturn("https://mock-s3-upload-url");

        mockMvc.perform(post("/api/uploadFile")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.key").isString())
                .andExpect(jsonPath("$.key")
                        .value(org.hamcrest.Matchers.endsWith("-week3.pdf")))
                // .andExpect(jsonPath("$.key").value(contains("week3.pdf")))
                .andExpect(jsonPath("$.uploadURL")
                        .value("https://mock-s3-upload-url"));

    }

}
