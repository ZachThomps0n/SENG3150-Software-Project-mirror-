package com.project.software_project;

import com.project.software_project.infrastructure.canvas.CanvasExternalAccessService;
import com.project.software_project.infrastructure.canvas.CanvasService;
import com.project.software_project.infrastructure.canvas.dtos.CanvasAssessmentsDto;
import com.project.software_project.infrastructure.canvas.dtos.CanvasEnrollmentDto;
import com.project.software_project.infrastructure.canvas.dtos.CanvasFilesDto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CanvasServiceTest {

    @Mock
    private CanvasExternalAccessService canvasExternalAccessService;

    @InjectMocks
    private CanvasService canvasService;

    // ---------- ListCourseAssessments ----------

    @Test
    void listCourseAssessments_returnsMappedData_onSuccess() {
        CanvasAssessmentsDto fake = new CanvasAssessmentsDto();
        fake.setId(1L);
        fake.setName("Assignment 1");
        fake.setPointsPossible(100L);

        when(canvasExternalAccessService.fetchCourseAssessments("123"))
                .thenReturn(new CanvasAssessmentsDto[] { fake });

        List<CanvasAssessmentsDto> result = canvasService.ListCourseAssessments("123");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Assignment 1", result.get(0).getName());
        assertEquals(100L, result.get(0).getPointsPossible());
    }

    @Test
    void listCourseAssessments_returnsNull_whenApiReturnsNull() {
        // CanvasExternalAccessService already catches API failures internally
        // and returns null, so we simulate that directly rather than throwing.
        when(canvasExternalAccessService.fetchCourseAssessments("123"))
                .thenReturn(null);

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

        when(canvasExternalAccessService.fetchCourseFiles("123"))
                .thenReturn(new CanvasFilesDto[] { fake });

        List<CanvasFilesDto> result = canvasService.ListCourseFiles("123");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Lecture Notes.pdf", result.get(0).getDisplayName());
    }

    @Test
    void listCourseFiles_returnsNull_whenApiReturnsNull() {
        when(canvasExternalAccessService.fetchCourseFiles("123"))
                .thenReturn(null);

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

        when(canvasExternalAccessService.fetchCourseEnrollments("123"))
                .thenReturn(new CanvasEnrollmentDto[] { fake });

        List<CanvasEnrollmentDto> result = canvasService.ListCourseEnrollments("123");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("active", result.get(0).getEnrollment_state());
    }

    @Test
    void listCourseEnrollments_returnsNull_whenApiReturnsNull() {
        when(canvasExternalAccessService.fetchCourseEnrollments("123"))
                .thenReturn(null);

        List<CanvasEnrollmentDto> result = canvasService.ListCourseEnrollments("123");

        assertNull(result);
    }

    // ---------- downloadCourseFile ----------

    @Test
    void downloadCourseFile_returnsExtractedData_onSuccess() {
        String fakeUrl = "http://canvas.docker/files/1/download";
        String expected = "file-bytes-content";

        when(canvasExternalAccessService.downloadCourseFile(eq(fakeUrl), any()))
                .thenReturn(expected);

        String result = canvasService.downloadCourseFile(fakeUrl, response -> expected);

        assertEquals(expected, result);
    }
}