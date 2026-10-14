package com.project.software_project.infrastructure.canvas;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.sql.Date;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResponseExtractor;

import com.project.software_project.entities.Assignment;
import com.project.software_project.entities.Course;
import com.project.software_project.entities.CourseContent;
import com.project.software_project.entities.University;
import com.project.software_project.entities.User;
import com.project.software_project.entities.UserEnrollment;
import com.project.software_project.entities.User_info;
import com.project.software_project.infrastructure.canvas.dtos.CanvasAssessmentsDto;
import com.project.software_project.infrastructure.canvas.dtos.CanvasEnrollmentDto;
import com.project.software_project.infrastructure.canvas.dtos.CanvasFilesDto;
import com.project.software_project.infrastructure.canvas.dtos.CanvasEnrollmentDto.CanvasUserInnerDto;
import com.project.software_project.infrastructure.storage.s3.S3Service;
import com.project.software_project.repositories.AssignmentRepository;
import com.project.software_project.repositories.CourseContentRepository;
import com.project.software_project.repositories.UserEnrollmentReposistory;
import com.project.software_project.repositories.UserInfoRepository;
import com.project.software_project.repositories.UserRepository;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class CanvasSyncingTest {
    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private UserEnrollmentReposistory userEnrollmentReposistory;

    @Mock
    private UserInfoRepository userInfoRepository;

    @Mock
    private UserRepository userRespository;

    @Mock
    private CanvasService canvasService;

    @Mock
    private S3Service s3Service;

    @Mock
    private CourseContentRepository courseContentRepository;

    @InjectMocks
    private CanvasSyncing canvasSyncing;

    private Course course;

    @BeforeEach
    void setUp() {
        course = mock(Course.class);
        lenient().when(course.getCourse_id()).thenReturn(1L);
    }

    private static final OffsetDateTime T1 = OffsetDateTime.parse("2026-09-01T10:00:00Z");
    private static final OffsetDateTime T2 = OffsetDateTime.parse("2026-09-02T10:00:00Z");

    // helper functions for stub data
    private CanvasFilesDto fileDto(long id, OffsetDateTime updated) {
        CanvasFilesDto dto = mock(CanvasFilesDto.class);
        lenient().when(dto.getId()).thenReturn(id);
        lenient().when(dto.getFilename()).thenReturn("week3.pdf");
        lenient().when(dto.getDisplayName()).thenReturn("Week 3");
        lenient().when(dto.getUrl()).thenReturn("http://canvas/file/" + id);
        lenient().when(dto.getUpdatedAt()).thenReturn(updated);
        lenient().when(dto.getCreatedAt()).thenReturn(T1);
        return dto;
    }

    private CanvasAssessmentsDto assessmentDto(long id, OffsetDateTime updated) {
        CanvasAssessmentsDto dto = mock(CanvasAssessmentsDto.class);
        lenient().when(dto.getId()).thenReturn(id);
        lenient().when(dto.getName()).thenReturn("Assignment 1");
        lenient().when(dto.getDueDate()).thenReturn(T2);
        lenient().when(dto.getUnlockAt()).thenReturn(T1);
        lenient().when(dto.getLockAt()).thenReturn(T2);
        lenient().when(dto.getPointsPossible()).thenReturn(30L); // match your type
        lenient().when(dto.getUpdatedAt()).thenReturn(updated);
        return dto;
    }

    private CanvasEnrollmentDto enrollmentDto(long id, String type, String state,
            String email, OffsetDateTime updated) {
        CanvasUserInnerDto innerUser = canvasUserInnerDto(email);

        CanvasEnrollmentDto dto = mock(CanvasEnrollmentDto.class);
        lenient().when(dto.getId()).thenReturn(id);
        lenient().when(dto.getType()).thenReturn(type);
        lenient().when(dto.getEnrollment_state()).thenReturn(state);
        lenient().when(dto.getUser()).thenReturn(innerUser);
        lenient().when(dto.getCreatedAt()).thenReturn(T1);
        lenient().when(dto.getUpdatedAt()).thenReturn(updated);
        return dto;
    }

    private CanvasUserInnerDto canvasUserInnerDto(String email) {
        CanvasUserInnerDto dto = mock(CanvasUserInnerDto.class);
        lenient().when(dto.getEmail()).thenReturn(email);
        lenient().when(dto.getName()).thenReturn("Test User");
        return dto;
    }

    @SuppressWarnings("unchecked")
    private void stubDownload(String body) {
        when(canvasService.<Void>downloadCourseFile(anyString(), any()))
                .thenAnswer(inv -> {
                    ClientHttpResponse response = mock(ClientHttpResponse.class);
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentLength(body.length());
                    lenient().doReturn(new ByteArrayInputStream(body.getBytes())).when(response).getBody();
                    lenient().doReturn(headers).when(response).getHeaders();
                    return ((ResponseExtractor<Void>) inv.getArgument(1)).extractData(response);
                });
    }

    private void stubStudentInApp(String email, long userId) {
        User_info info = mock(User_info.class);
        lenient().when(info.getUserId()).thenReturn(userId);
        lenient().when(userInfoRepository.findByEmail(email)).thenReturn(info);
        lenient().when(userRespository.findById(userId))
                .thenReturn(Optional.of(User.builder().userId(userId).build()));
    }

    @Test
    void syncCanvasFiles_withCourseFiles() {
        CanvasFilesDto canvasFilDto = fileDto(100L, T1);
        when(canvasService.ListCourseFiles("1")).thenReturn(List.of(canvasFilDto));
        when(courseContentRepository.findAllCourseById(1L)).thenReturn(List.of());
        stubDownload("pdf-test-bytes");

        canvasSyncing.syncCanvasFiles(course);

        ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
        verify(s3Service).putObject(any(CourseContent.class), any(InputStream.class), key.capture());
        assertTrue(key.getValue().endsWith("-week3.pdf"));

        ArgumentCaptor<CourseContent> savedCourseContent = ArgumentCaptor.forClass(CourseContent.class);
        verify(courseContentRepository).save(savedCourseContent.capture());
        assertEquals(key.getValue(), savedCourseContent.getValue().getS3Key());
        assertEquals(100L, savedCourseContent.getValue().getCanvas_id());
    }

    @Test
    void syncCanvasFiles_unchangedFile_doesNothing() {
        CourseContent existing = new CourseContent();
        existing.setCanvas_id(100L);
        existing.setUpdatedAt(T1.toLocalDateTime());

        CanvasFilesDto dto = fileDto(100L, T1);
        when(canvasService.ListCourseFiles("1")).thenReturn(List.of(dto));
        when(courseContentRepository.findAllCourseById(1L)).thenReturn(List.of(existing));

        canvasSyncing.syncCanvasFiles(course);

        verify(canvasService, never()).downloadCourseFile(anyString(), any());
        verify(courseContentRepository, never()).save(any());
    }

    @Test
    void syncCanvasFiles_updatedFile_reusesIdAndS3Key() {
        CourseContent existing = new CourseContent();
        existing.setCanvas_id(100L);
        existing.setCourse_content_id(7L);
        existing.setS3Key("old-key.pdf");
        existing.setUpdatedAt(T1.toLocalDateTime());

        CanvasFilesDto dto = fileDto(100L, T2);
        when(canvasService.ListCourseFiles("1")).thenReturn(List.of(dto));
        when(courseContentRepository.findAllCourseById(1L)).thenReturn(List.of(existing));
        stubDownload("new-bytes");

        canvasSyncing.syncCanvasFiles(course);

        verify(s3Service).putObject(any(), any(InputStream.class), eq("old-key.pdf"));
        ArgumentCaptor<CourseContent> saved = ArgumentCaptor.forClass(CourseContent.class);
        verify(courseContentRepository).save(saved.capture());
        assertEquals(7L, saved.getValue().getCourse_content_id());
    }

    @Test
    void syncCanvasFiles_s3Fails_doesNotSave() {
        CanvasFilesDto canvasFilDto = fileDto(100L, T1);
        when(canvasService.ListCourseFiles("1")).thenReturn(List.of(canvasFilDto));
        when(courseContentRepository.findAllCourseById(1L)).thenReturn(List.of());
        stubDownload("bytes");
        doThrow(new RuntimeException("s3 down")).when(s3Service).putObject(any(), any(), anyString());

        canvasSyncing.syncCanvasFiles(course);

        verify(courseContentRepository, never()).save(any());
    }

    @Test
    void syncCanvasAssignments_newAssignment_isSaved() {
        CanvasAssessmentsDto dto = assessmentDto(100L, T1);
        when(canvasService.ListCourseAssessments("1")).thenReturn(List.of(dto));
        when(assignmentRepository.findAllByCourseId(1L)).thenReturn(List.of());

        canvasSyncing.syncCanvasAssignments(course);

        ArgumentCaptor<Assignment> saved = ArgumentCaptor.forClass(Assignment.class);
        verify(assignmentRepository).save(saved.capture());
        assertEquals("Assignment 1", saved.getValue().getAssessmentName());
        assertEquals(100L, saved.getValue().getCanvasId());
    }

    @Test
    void syncCanvasAssignments_unchangedAssignment_isNotSaved() {
        Assignment existing = new Assignment();
        existing.setAssignmentId(1L);
        existing.setCanvasId(100L);
        existing.setUpdatedAt(T1.toLocalDateTime());

        CanvasAssessmentsDto dto = assessmentDto(100L, T1);
        when(canvasService.ListCourseAssessments("1")).thenReturn(List.of(dto));
        when(assignmentRepository.findAllByCourseId(1L)).thenReturn(List.of(existing));

        canvasSyncing.syncCanvasAssignments(course);

        verify(assignmentRepository, never()).save(any());
    }

    @Test
    void syncCanvasAssignments_updatedAssignment_savesWithExistingId() {
        Assignment existing = new Assignment();
        existing.setAssignmentId(1L);
        existing.setCanvasId(100L);
        existing.setUpdatedAt(T1.toLocalDateTime());

        CanvasAssessmentsDto dto = assessmentDto(100L, T2);
        when(canvasService.ListCourseAssessments("1")).thenReturn(List.of(dto));
        when(assignmentRepository.findAllByCourseId(1L)).thenReturn(List.of(existing));

        canvasSyncing.syncCanvasAssignments(course);

        ArgumentCaptor<Assignment> saved = ArgumentCaptor.forClass(Assignment.class);
        verify(assignmentRepository).save(saved.capture());
        assertEquals(1L, saved.getValue().getAssignmentId()); // Ensures it updates the same row
    }

    @Test
    void syncCanvasAssignments_nullLockDates_doesNotThrow() {
        CanvasAssessmentsDto dto = assessmentDto(100L, T1);
        when(dto.getLockAt()).thenReturn(null);
        when(dto.getUnlockAt()).thenReturn(null);
        when(canvasService.ListCourseAssessments("1")).thenReturn(List.of(dto));
        when(assignmentRepository.findAllByCourseId(1L)).thenReturn(List.of());

        assertDoesNotThrow(() -> canvasSyncing.syncCanvasAssignments(course));

        verify(assignmentRepository).save(any());
    }

    @Test
    void syncCanvasEnrollments_typeIsCaseInsensitive() {
        stubStudentInApp("test@email.com", 5L);
        CanvasEnrollmentDto dto = enrollmentDto(1L, "STUDENTENROLLMENT", "active", "test@email.com", T1);
        when(canvasService.ListCourseEnrollments("1")).thenReturn(List.of(dto));
        when(userEnrollmentReposistory.findAllByCourseId(1L)).thenReturn(List.of());

        canvasSyncing.syncCanvasEnrollments(course);

        verify(userEnrollmentReposistory).save(any(UserEnrollment.class));
    }

    @Test
    void syncCanvasEnrollments_studentNotInApp_isSkipped() {
        CanvasEnrollmentDto dto = enrollmentDto(1L, "StudentEnrollment", "active", "test@email.com", T1);
        when(canvasService.ListCourseEnrollments("1")).thenReturn(List.of(dto));
        when(userEnrollmentReposistory.findAllByCourseId(1L)).thenReturn(List.of());
        when(userInfoRepository.findByEmail("test@email.com")).thenReturn(null);

        canvasSyncing.syncCanvasEnrollments(course);

        verify(userEnrollmentReposistory, never()).save(any());
        verifyNoInteractions(userRespository);
    }

    @Test
    void syncCanvasEnrollments_newActiveStudent_savedAsEnrolled() {
        stubStudentInApp("test@email.com", 5L);
        CanvasEnrollmentDto dto = enrollmentDto(1L, "StudentEnrollment", "active", "test@email.com", T1);
        when(canvasService.ListCourseEnrollments("1")).thenReturn(List.of(dto));
        when(userEnrollmentReposistory.findAllByCourseId(1L)).thenReturn(List.of());

        canvasSyncing.syncCanvasEnrollments(course);

        ArgumentCaptor<UserEnrollment> saved = ArgumentCaptor.forClass(UserEnrollment.class);
        verify(userEnrollmentReposistory).save(saved.capture());
        assertTrue(saved.getValue().getCurrentlyEnrolled());
        assertEquals(5L, saved.getValue().getUser().getUserId());
        assertEquals(1L, saved.getValue().getCanvasId());
    }

    @Test
    void syncCanvasEnrollments_newCompletedStudent_savedAsNotEnrolled() {
        stubStudentInApp("test@email.com", 5L);
        CanvasEnrollmentDto dto = enrollmentDto(1L, "StudentEnrollment", "completed", "test@email.com", T1);
        when(canvasService.ListCourseEnrollments("1")).thenReturn(List.of(dto));
        when(userEnrollmentReposistory.findAllByCourseId(1L)).thenReturn(List.of());

        canvasSyncing.syncCanvasEnrollments(course);

        ArgumentCaptor<UserEnrollment> saved = ArgumentCaptor.forClass(UserEnrollment.class);
        verify(userEnrollmentReposistory).save(saved.capture());
        assertFalse(saved.getValue().getCurrentlyEnrolled());
    }

    @Test
    void syncCanvasEnrollments_existingNewerUpdate_updatesPresentRecord() {
        stubStudentInApp("test@email.com", 5L);
        UserEnrollment existing = new UserEnrollment();
        existing.setCanvasId(1L);
        existing.setCurrentlyEnrolled(true);
        existing.setUpdatedAt(T1.toLocalDateTime());

        CanvasEnrollmentDto dto = enrollmentDto(1L, "StudentEnrollment", "completed", "test@email.com", T2);
        when(canvasService.ListCourseEnrollments("1")).thenReturn(List.of(dto));
        when(userEnrollmentReposistory.findAllByCourseId(1L)).thenReturn(List.of(existing));

        canvasSyncing.syncCanvasEnrollments(course);

        verify(userEnrollmentReposistory).save(existing); // same object, mutated
        assertFalse(existing.getCurrentlyEnrolled());
        assertEquals(T2.toLocalDateTime(), existing.getUpdatedAt());
    }

    @Test
    void syncCanvasEnrollments_existingUnchanged_isNotSaved() {
        stubStudentInApp("test@email.com", 5L);
        UserEnrollment existing = new UserEnrollment();
        existing.setCanvasId(1L);
        existing.setUpdatedAt(T1.toLocalDateTime());

        CanvasEnrollmentDto dto = enrollmentDto(1L, "StudentEnrollment", "active", "test@email.com", T1);
        when(canvasService.ListCourseEnrollments("1")).thenReturn(List.of(dto));
        when(userEnrollmentReposistory.findAllByCourseId(1L)).thenReturn(List.of(existing));

        canvasSyncing.syncCanvasEnrollments(course);

        verify(userEnrollmentReposistory, never()).save(any());
    }

    @Test
    void syncCanvasEnrollments_userMissingInDb_throws() {
        User_info info = mock(User_info.class);
        when(info.getUserId()).thenReturn(5L);
        when(userInfoRepository.findByEmail("test@email.com")).thenReturn(info);
        when(userRespository.findById(5L)).thenReturn(Optional.empty());

        CanvasEnrollmentDto dto = enrollmentDto(1L, "StudentEnrollment", "active", "test@email.com", T1);
        when(canvasService.ListCourseEnrollments("1")).thenReturn(List.of(dto));
        when(userEnrollmentReposistory.findAllByCourseId(1L)).thenReturn(List.of());

        assertThrows(EntityNotFoundException.class,
                () -> canvasSyncing.syncCanvasEnrollments(course));
    }

}
