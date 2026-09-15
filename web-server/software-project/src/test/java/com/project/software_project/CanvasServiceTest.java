package com.project.software_project;

import com.project.software_project.infrastructure.canvas.CanvasAssessmentsDto;
import com.project.software_project.infrastructure.canvas.CanvasEnrollmentDto;
import com.project.software_project.infrastructure.canvas.CanvasFilesDto;
import com.project.software_project.infrastructure.canvas.CanvasService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CanvasServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private CanvasService canvasService;

    // ---------- ListCourseAssessments ----------

    @Test
    void listCourseAssessments_returnsMappedData_onSuccess() {
        CanvasAssessmentsDto fake = new CanvasAssessmentsDto();
        fake.setId(1L);
        fake.setName("Assignment 1");
        fake.setPointsPossible(100L); 

        CanvasAssessmentsDto[] fakeArray = new CanvasAssessmentsDto[] { fake };
        ResponseEntity<CanvasAssessmentsDto[]> fakeResponse = ResponseEntity.ok(fakeArray);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(CanvasAssessmentsDto[].class)
        )).thenReturn(fakeResponse);

        List<CanvasAssessmentsDto> result = canvasService.ListCourseAssessments("123");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Assignment 1", result.get(0).getName());
        assertEquals(100L, result.get(0).getPointsPossible());
    }

    @Test
    void listCourseAssessments_returnsNull_whenApiThrows() {
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(CanvasAssessmentsDto[].class)
        )).thenThrow(new RuntimeException("Canvas unreachable"));

        List<CanvasAssessmentsDto> result = canvasService.ListCourseAssessments("123");

        assertNull(result);
    }

    // ---------- ListCourseFiles ----------

    @Test
    void listCourseFiles_returnsMappedData_onSuccess() {
        CanvasFilesDto fake = new CanvasFilesDto();
        fake.setId(1L);
        fake.setDisplayName("Lecture Notes.pdf");
        fake.setFilename("lecture-notes.pdf");

        CanvasFilesDto[] fakeArray = new CanvasFilesDto[] { fake };
        ResponseEntity<CanvasFilesDto[]> fakeResponse = ResponseEntity.ok(fakeArray);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(CanvasFilesDto[].class)
        )).thenReturn(fakeResponse);

        List<CanvasFilesDto> result = canvasService.ListCourseFiles("123");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Lecture Notes.pdf", result.get(0).getDisplayName());
    }

    @Test
    void listCourseFiles_returnsNull_whenApiThrows() {
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(CanvasFilesDto[].class)
        )).thenThrow(new RuntimeException("Canvas unreachable"));

        List<CanvasFilesDto> result = canvasService.ListCourseFiles("123");

        assertNull(result);
    }

    // ---------- ListCourseEnrollments ----------

    @Test
    void listCourseEnrollments_returnsMappedData_onSuccess() {
        CanvasEnrollmentDto fake = new CanvasEnrollmentDto();
        fake.setId(1L);
        fake.setCourseId(123L);
        fake.setType("StudentEnrollment");
        fake.setEnrollment_state("active");

        CanvasEnrollmentDto[] fakeArray = new CanvasEnrollmentDto[] { fake };
        ResponseEntity<CanvasEnrollmentDto[]> fakeResponse = ResponseEntity.ok(fakeArray);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(CanvasEnrollmentDto[].class)
        )).thenReturn(fakeResponse);

        List<CanvasEnrollmentDto> result = canvasService.ListCourseEnrollments("123");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("active", result.get(0).getEnrollment_state());
    }

    @Test
    void listCourseEnrollments_returnsNull_whenApiThrows() {
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(CanvasEnrollmentDto[].class)
        )).thenThrow(new RuntimeException("Canvas unreachable"));

        List<CanvasEnrollmentDto> result = canvasService.ListCourseEnrollments("123");

        assertNull(result);
    }

    // ---------- downloadCourseFile ----------

    @Test
    void downloadCourseFile_returnsExtractedData_onSuccess() {
        String fakeUrl = "http://canvas.docker/files/1/download";
        String expected = "file-bytes-content";

        when(restTemplate.execute(eq(fakeUrl), eq(HttpMethod.GET), any(), any()))
                .thenReturn(expected);

        String result = canvasService.downloadCourseFile(fakeUrl, response -> expected);

        assertEquals(expected, result);
    }
}