package com.project.software_project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.springframework.http.MediaType;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.software_project.dtos.FileDto;
import com.project.software_project.entities.CourseContent;
import com.project.software_project.entities.UserContent;
import com.project.software_project.infrastructure.openAI.OpenAIExternalAccessService;
import com.project.software_project.infrastructure.storage.s3.S3Service;
import com.project.software_project.repositories.CourseContentRepository;
import com.project.software_project.repositories.UserContentRepository;

@SpringBootTest(properties = {
                "AWS_ACCESS_KEY=test-access-key",
                "AWS_SECRET_ACCESS_KEY=test-secret-key",
                "AWS_REGION=ap-southeast-2",
                "AWS_BUCKET=software-project-test"
})
@AutoConfigureMockMvc(addFilters = false)
public class FileServiceTest {

        @MockitoBean
        private S3Service s3Service;

        @MockitoBean
        private UserContentRepository userContentRepository;

        @MockitoBean
        private CourseContentRepository courseContentRepository;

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

        @Test
        void retrieveCourseFile_generatePresgiendUrl() throws Exception {
                String key = "0d180c39-0a20-4c2f-98b8-5da7735beeca-1776485081_175__week3-lecture-2.pdf";

                CourseContent courseContent = new CourseContent();
                courseContent.setContentType("application/pdf");
                courseContent.setS3Key(key);

                when(courseContentRepository.findByS3Key(key))
                                .thenReturn(courseContent);

                when(s3Service.generateGetURL(any(), any()))
                                .thenReturn("https://0d180c39-0a20-4c2f-98b8-5da7735beeca-1776485081_175__week3-lecture-2");

                mockMvc.perform(get("/api/retrieveCourseFile")
                                .param("key", key))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.contentType")
                                                .value("application/pdf"))
                                .andExpect(jsonPath("$.presignedURL")
                                                .value("https://0d180c39-0a20-4c2f-98b8-5da7735beeca-1776485081_175__week3-lecture-2"));
        }

        @Test
        void retrieveCourseFile_NoKey() throws Exception {
                mockMvc.perform(get("/api/retrieveCourseFile"))
                                .andExpect(status().isNotAcceptable());

                verifyNoInteractions(courseContentRepository);
                verifyNoInteractions(s3Service);
        }

        @Test
        void retrieveCourseFile_noCourseContent() throws Exception {
                String key = "0d180c39-0a20-4c2f-98b8-5da7735beeca-1776485081_175__week3-lecture-2.pdf";

                when(courseContentRepository.findByS3Key(key))
                                .thenReturn(null);

                mockMvc.perform(get("/api/retrieveCourseFile")
                                .param("key", key))
                                .andExpect(status().isNotAcceptable());

                verify(courseContentRepository).findByS3Key(key);
                verifyNoInteractions(s3Service);
        }

        @Test
        void retrieveUnknownFile_courseContent_generatePresgiendUrl() throws Exception {
                String key = "0d180c39-0a20-4c2f-98b8-5da7735beeca-1776485081_175__week3-lecture-2.pdf";

                CourseContent courseContent = new CourseContent();
                courseContent.setContentType("application/pdf");
                courseContent.setS3Key(key);

                when(courseContentRepository.findByS3Key(key))
                                .thenReturn(courseContent);

                when(s3Service.generateGetURL(any(), any()))
                                .thenReturn("https://0d180c39-0a20-4c2f-98b8-5da7735beeca-1776485081_175__week3-lecture-2");

                mockMvc.perform(get("/api/retrieveUnkownFileType")
                                .param("key", key))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.contentType")
                                                .value("application/pdf"))
                                .andExpect(jsonPath("$.presignedURL")
                                                .value("https://0d180c39-0a20-4c2f-98b8-5da7735beeca-1776485081_175__week3-lecture-2"));
        }

        @Test
        void retrieveUnknownFile_userContent_generatePresgiendUrl() throws Exception {
                String key = "aeb46d19-f98e-4484-a77a-5b4efe40ef12-week3.pdf";

                UserContent userContent = new UserContent();
                userContent.setContentType("application/pdf");
                userContent.setS3Key(key);

                when(userContentRepository.findByS3Key(key))
                                .thenReturn(userContent);

                when(s3Service.generateGetURL(any(), any()))
                                .thenReturn("https://aeb46d19-f98e-4484-a77a-5b4efe40ef12-week3");

                mockMvc.perform(get("/api/retrieveUnkownFileType")
                                .param("key", key))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.contentType")
                                                .value("application/pdf"))
                                .andExpect(jsonPath("$.presignedURL")
                                                .value("https://aeb46d19-f98e-4484-a77a-5b4efe40ef12-week3"));
        }

        @Test
        void retrieveUnknownFile_NoKey() throws Exception {
                mockMvc.perform(get("/api/retrieveUnkownFileType"))
                                .andExpect(status().isNotAcceptable());

                verifyNoInteractions(courseContentRepository);
                verifyNoInteractions(s3Service);
        }

        @Test
        void retrieveUnknownFile_noContent() throws Exception {
                String courseKey = "0d180c39-0a20-4c2f-98b8-5da7735beeca-1776485081_175__week3-lecture-2.pdf";
                String userKey = "aeb46d19-f98e-4484-a77a-5b4efe40ef12-week3.pdf";

                when(courseContentRepository.findByS3Key(courseKey))
                                .thenReturn(null);

                mockMvc.perform(get("/api/retrieveUnkownFileType")
                                .param("key", courseKey))
                                .andExpect(status().isNotFound());

                verify(courseContentRepository).findByS3Key(courseKey);
                verifyNoInteractions(s3Service);

                when(courseContentRepository.findByS3Key(
                                userKey))
                                .thenReturn(null);

                mockMvc.perform(get("/api/retrieveUnkownFileType")
                                .param("key", userKey))
                                .andExpect(status().isNotFound());

                verify(courseContentRepository).findByS3Key(userKey);
                verifyNoInteractions(s3Service);
        }

        @Test
        void retrieveAllUserFiles_success() throws Exception {
                Long userId = 1L;

                FileDto.RetrieveAllRequest request = new FileDto.RetrieveAllRequest();
                request.setId(userId);

                UserContent file1 = new UserContent();
                file1.setFileName("week3.pdf");
                file1.setContentType("application/pdf");
                file1.setS3Key("file1-week3.pdf");

                UserContent file2 = new UserContent();
                file2.setFileName("week4.pdf");
                file2.setContentType("application/pdf");
                file2.setS3Key("file2-week4.pdf");

                List<UserContent> userFiles = List.of(file1, file2);

                when(userContentRepository.findByUserID(userId))
                                .thenReturn(userFiles);

                mockMvc.perform(get("/api/allUserFiles")
                                .param("id", "1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.usersContent").isArray())
                                .andExpect(jsonPath("$.usersContent.length()").value(2));
                ;

                verify(userContentRepository).findByUserID(userId);
        }

        @Test
        void retrieveAllUserFiles_noUserContent() throws Exception {
                Long userId = 1L;

                when(userContentRepository.findByUserID(userId))
                                .thenReturn(List.of());

                mockMvc.perform(get("/api/allUserFiles")
                                .param("id", "1"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.usersContent").isArray())
                                .andExpect(jsonPath("$.usersContent.length()").value(0));

                verify(userContentRepository).findByUserID(userId);
        }

        @Test
        void retrieveAllCourseFiles_success() throws Exception {
                Long courseId = 1L;

                CourseContent file1 = new CourseContent();
                file1.setFileName("week3.pdf");
                file1.setContentType("application/pdf");
                file1.setS3Key("file1-week3.pdf");

                CourseContent file2 = new CourseContent();
                file2.setFileName("week4.pdf");
                file2.setContentType("application/pdf");
                file2.setS3Key("file2-week4.pdf");

                List<CourseContent> courseFiles = List.of(file1, file2);

                when(courseContentRepository.findAllCourseById(courseId))
                                .thenReturn(courseFiles);

                mockMvc.perform(get("/api/allCourseFiles")
                                .param("id", "1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.courseContent").isArray())
                                .andExpect(jsonPath("$.courseContent.length()").value(2));

                verify(courseContentRepository).findAllCourseById(courseId);
        }

        @Test
        void retrieveAllCourseFiles_noCousreContent() throws Exception {
                Long courseId = 1L;

                when(courseContentRepository.findAllCourseById(courseId))
                                .thenReturn(List.of());

                mockMvc.perform(get("/api/allCourseFiles")
                                .param("id", "1"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.courseContent").isArray())
                                .andExpect(jsonPath("$.courseContent.length()").value(0));

                verify(courseContentRepository).findAllCourseById(courseId);
        }

        @Test
        void deleteUserFile_success() throws Exception {
                String key = "file1-week3.pdf";

                FileDto.ModifyRequest request = new FileDto.ModifyRequest();
                request.setKey(key);

                UserContent selectedFile = new UserContent();
                selectedFile.setUser_content_id(1L);
                selectedFile.setS3Key(key);

                when(userContentRepository.findByS3Key(key))
                                .thenReturn(selectedFile);

                when(s3Service.removeObject(key))
                                .thenReturn(true);

                mockMvc.perform(post("/api/deleteUserFile")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(content().string("Deleted Object"));

                verify(userContentRepository).findByS3Key(key);
                verify(userContentRepository).deleteById(1L);
                verify(s3Service).removeObject(key);
        }

        @Test
        void deleteUserFile_noKey() throws Exception {
                FileDto.ModifyRequest request = new FileDto.ModifyRequest();

                mockMvc.perform(post("/api/deleteUserFile")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().string("Invalid request"));

                verifyNoInteractions(userContentRepository);
                verifyNoInteractions(s3Service);
        }

        @Test
        void deleteUserFile_s3Fail() throws Exception {
                String key = "file1-week3.pdf";

                FileDto.ModifyRequest request = new FileDto.ModifyRequest();
                request.setKey(key);

                UserContent selectedFile = new UserContent();
                selectedFile.setUser_content_id(1L);
                selectedFile.setS3Key(key);

                when(userContentRepository.findByS3Key(key))
                                .thenReturn(selectedFile);

                when(s3Service.removeObject(key))
                                .thenReturn(false);

                mockMvc.perform(post("/api/deleteUserFile")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().string("Invalid request"));

                verify(userContentRepository).findByS3Key(key);
                verify(userContentRepository).deleteById(1L);
                verify(s3Service).removeObject(key);
        }

        @Test
        void renameUserFile_success() throws Exception {
                String key = "file1-week3.pdf";

                FileDto.ModifyRequest request = new FileDto.ModifyRequest();
                request.setKey(key);
                request.setFileName("week4.pdf");

                UserContent selectedFile = new UserContent();
                selectedFile.setUser_content_id(1L);
                selectedFile.setS3Key(key);
                selectedFile.setFileName("week3.pdf");

                when(userContentRepository.findByS3Key(key))
                                .thenReturn(selectedFile);

                mockMvc.perform(post("/api/renameUserFile")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(content().string("File is renamed"));

                verify(userContentRepository).findByS3Key(key);
                verify(userContentRepository).save(selectedFile);

                assertEquals("week4.pdf", selectedFile.getFileName());

                verifyNoInteractions(s3Service);
        }

        @Test
        void renameUserFile_noKey() throws Exception {
                FileDto.ModifyRequest request = new FileDto.ModifyRequest();
                request.setFileName("week4.pdf");

                mockMvc.perform(post("/api/renameUserFile")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().string("Invalid request"));

                verifyNoInteractions(userContentRepository);
                verifyNoInteractions(s3Service);
        }

        @Test
        void renameUserFile_noFileName() throws Exception {
                FileDto.ModifyRequest request = new FileDto.ModifyRequest();
                request.setKey("file1-week3.pdf");

                mockMvc.perform(post("/api/renameUserFile")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().string("Invalid request"));

                verifyNoInteractions(userContentRepository);
                verifyNoInteractions(s3Service);
        }

        @Test
        void renameUserFile_caught_exception() throws Exception {
                String key = "file1-week3.pdf";

                FileDto.ModifyRequest request = new FileDto.ModifyRequest();
                request.setKey(key);
                request.setFileName("week4.pdf");

                UserContent selectedFile = new UserContent();
                selectedFile.setUser_content_id(1L);
                selectedFile.setS3Key(key);
                selectedFile.setFileName("week3.pdf");

                when(userContentRepository.findByS3Key(key))
                                .thenReturn(null);

                mockMvc.perform(post("/api/renameUserFile")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().string("Invalid request"));

                verify(userContentRepository).findByS3Key(key);

                verifyNoInteractions(s3Service);
        }

}
