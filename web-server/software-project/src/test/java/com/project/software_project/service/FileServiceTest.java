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

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.ArgumentMatchers.eq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.software_project.dtos.FileDto;
import com.project.software_project.entities.UserContent;
import com.project.software_project.infrastructure.openAI.OpenAIExternalAccessService;
import com.project.software_project.infrastructure.storage.s3.S3Service;
import com.project.software_project.repositories.UserContentRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class FileServiceTest {

        @MockitoBean
        private S3Service s3Service;

        @MockitoBean
        private UserContentRepository userContentRepository;

        @MockitoBean
        private OpenAIExternalAccessService openAIExternalAccessService;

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

                when(s3Service.generatePutURL(any(), any(), any()))
                                .thenReturn("https://mock-s3-upload-url");

                mockMvc.perform(post("/api/uploadFile")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.key").isString())
                                .andExpect(jsonPath("$.key")
                                                .value(org.hamcrest.Matchers.endsWith("-week3.pdf")))
                                .andExpect(jsonPath("$.uploadURL")
                                                .value("https://mock-s3-upload-url"));
        }

        @Test
        void uploadFile_generatePresignedUrl_oversized() throws Exception {

                FileDto.UploadRequest request = new FileDto.UploadRequest();

                request.setFileName("week3.pdf");
                request.setContentType("application/pdf");
                request.setCourseID(2L);
                request.setSize(1159767001);

                when(s3Service.generatePutURL(any(), any(), any()))
                                .thenReturn("https://mock-s3-upload-url");

                mockMvc.perform(post("/api/uploadFile")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isNotAcceptable());
        }

        @Test
        void retrieveUserFile_generatePresignedUrl() throws Exception {
                String key = "aeb46d19-f98e-4484-a77a-5b4efe40ef12-week3.pdf";

                UserContent userContent = new UserContent();
                userContent.setContentType("application/pdf");
                userContent.setS3Key(key);

                when(userContentRepository.findByS3Key(key))
                                .thenReturn(userContent);

                when(s3Service.generateGetURL(any(), any()))
                                .thenReturn("https://aeb46d19-f98e-4484-a77a-5b4efe40ef12-week3");

                mockMvc.perform(get("/api/retrieveUserFile")
                                .param("key", key))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.contentType")
                                                .value("application/pdf"))
                                .andExpect(jsonPath("$.presignedURL")
                                                .value("https://aeb46d19-f98e-4484-a77a-5b4efe40ef12-week3"));

        }

        @Test
        void retrieveUserFile_noKey() throws Exception {
                mockMvc.perform(get("/api/retrieveUserFile"))
                                .andExpect(status().isNotAcceptable());

                verifyNoInteractions(userContentRepository);
                verifyNoInteractions(s3Service);
        }

        @Test
        void retrieveUserFile_noUserContent() throws Exception {
                String key = "aeb46d19-f98e-4484-a77a-5b4efe40ef12-week3.pdf";

                when(userContentRepository.findByS3Key(key))
                                .thenReturn(null);

                mockMvc.perform(get("/api/retrieveUserFile")
                                .param("key", key))
                                .andExpect(status().isNotAcceptable());

                verify(userContentRepository).findByS3Key(key);
                verifyNoInteractions(s3Service);
        }
}
