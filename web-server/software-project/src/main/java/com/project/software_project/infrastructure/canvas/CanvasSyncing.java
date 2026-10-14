package com.project.software_project.infrastructure.canvas;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.project.software_project.entities.Assignment;
import com.project.software_project.entities.Course;
import com.project.software_project.entities.CourseContent;
import com.project.software_project.entities.User;
import com.project.software_project.entities.UserEnrollment;
import com.project.software_project.entities.User_info;
import com.project.software_project.infrastructure.canvas.dtos.CanvasAssessmentsDto;
import com.project.software_project.infrastructure.canvas.dtos.CanvasEnrollmentDto;
import com.project.software_project.infrastructure.canvas.dtos.CanvasFilesDto;

import com.project.software_project.infrastructure.storage.s3.S3Service;
import com.project.software_project.repositories.AssignmentRepository;
import com.project.software_project.repositories.CourseContentRepository;
import com.project.software_project.repositories.UserEnrollmentReposistory;
import com.project.software_project.repositories.UserInfoRepository;
import com.project.software_project.repositories.UserRepository;
import com.project.software_project.service.DashconfigService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.http.client.ClientHttpResponse;

@Service
public class CanvasSyncing {
    private static final Logger log = LoggerFactory.getLogger(DashconfigService.class);

    @Autowired
    private CourseContentRepository courseContentRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private UserEnrollmentReposistory userEnrollmentReposistory;

    @Autowired
    private UserInfoRepository userInfoRepository;

    @Autowired
    private UserRepository userRespository;

    @Autowired
    private CanvasService canvasService;

    @Autowired
    private S3Service s3Service;

    /**
     * Sync all the file information to do with this course.
     * 
     * @param course - Targeted course to be synced
     */
    @Async("fileSyncExecutor")
    public void syncCanvasFiles(Course course) {
        List<CanvasFilesDto> incomingCourseContent = canvasService.ListCourseFiles(course.getCourse_id().toString());

        List<CourseContent> currentCourseContent = courseContentRepository.findAllCourseById(course.getCourse_id());

        Map<Long, CourseContent> dbMap = currentCourseContent.stream()
                .collect(Collectors.toMap(CourseContent::getCanvas_id, c -> c));

        for (CanvasFilesDto incoming : incomingCourseContent) {
            CourseContent c = new CourseContent();
            c.setCourse(course);
            c.setDisplayName(incoming.getDisplayName());
            c.setFileName(incoming.getFilename());
            c.setContentType(incoming.getContentType());
            c.setFileSize(incoming.getSize());
            c.setCanvas_id(incoming.getId());
            c.setUpdatedAt(incoming.getUpdatedAt().toLocalDateTime());
            c.setCreatedAt(incoming.getCreatedAt().toLocalDateTime());

            CourseContent present = dbMap.get(c.getCanvas_id());

            if (present == null) {
                String key;

                key = UUID.randomUUID().toString() + "-" + c.getFileName();

                canvasService.<Void>downloadCourseFile(incoming.getUrl(), (ClientHttpResponse response) -> {

                    try (InputStream inputStream = response.getBody()) {

                        long fileSize = response.getHeaders().getContentLength();

                        if (fileSize <= 0) {
                            log.error("NOTICE: Incorrect file size in headers, check if file was inserted");
                            fileSize = c.getFileSize();
                        }

                        c.setFileSize(fileSize);
                        s3Service.putObject(c, inputStream, key);
                        c.setS3Key(key);

                        courseContentRepository.save(c);
                    } catch (Exception e) {
                        log.error("Failed to download file from canvas", e);
                    }
                    return null;
                });
            } else if (c.getUpdatedAt().isAfter(present.getUpdatedAt())) {

                canvasService.<Void>downloadCourseFile(incoming.getUrl(), (ClientHttpResponse response) -> {

                    try (InputStream inputStream = response.getBody()) {
                        c.setCourse_content_id(present.getCourse_content_id());
                        c.setS3Key(present.getS3Key());

                        s3Service.putObject(c, inputStream, present.getS3Key());

                        courseContentRepository.save(c);
                    } catch (Exception e) {
                        log.error("Failed to download file from canvas", e);
                    }
                    return null;
                });

            }
        }
    }

    /**
     * Sync all the assignment information to do with this course.
     * 
     * @param course - Targeted course to be synced
     */
    @Async("fileSyncExecutor")
    public void syncCanvasAssignments(Course course) {
        List<CanvasAssessmentsDto> incomingAssignments = canvasService
                .ListCourseAssessments(course.getCourse_id().toString());

        List<Assignment> currentAssignments = assignmentRepository.findAllByCourseId(course.getCourse_id());

        Map<Long, Assignment> dbMap = currentAssignments.stream()
                .filter(a -> a.getCanvasId() != null)
                .collect(Collectors.toMap(Assignment::getCanvasId, a -> a));

        for (CanvasAssessmentsDto incoming : incomingAssignments) {
            Assignment a = new Assignment();
            a.setCourse(course);
            a.setAssessmentName(incoming.getName());
            a.setCanvasId(incoming.getId());
            a.setDue_date(toLocalTime(incoming.getDueDate()));
            a.setUnlock_at(toLocalTime(incoming.getUnlockAt()));
            a.setLock_at(toLocalTime(incoming.getLockAt()));
            a.setWeighting(incoming.getPointsPossible());
            a.setUpdatedAt(toLocalTime(incoming.getUpdatedAt()));

            Assignment present = dbMap.get(a.getCanvasId());

            if (present == null) {
                assignmentRepository.save(a);
            } else if (a.getUpdatedAt() != null
                    && (present.getUpdatedAt() == null || a.getUpdatedAt().isAfter(present.getUpdatedAt()))) {
                a.setAssignmentId(present.getAssignmentId());
                a.setCreatedAt(present.getCreatedAt());
                assignmentRepository.save(a);
            }
        }
    }

    public static LocalDateTime toLocalTime(OffsetDateTime t) {
        return t == null ? null : t.toLocalDateTime();
    }

    /**
     * Sync all the enrollment information to do with this course.
     * 
     * @param course - Targeted course to be synced
     */
    @Async("fileSyncExecutor")
    public void syncCanvasEnrollments(Course course) {
        List<CanvasEnrollmentDto> incomingEnrollments = canvasService
                .ListCourseEnrollments(course.getCourse_id().toString());

        List<UserEnrollment> currentEnrollments = userEnrollmentReposistory.findAllByCourseId(course.getCourse_id());

        Map<Long, UserEnrollment> dbMap = currentEnrollments.stream()
                .collect(Collectors.toMap(UserEnrollment::getCanvasId, a -> a));

        for (CanvasEnrollmentDto incoming : incomingEnrollments) {
            if (!incoming.getType().equalsIgnoreCase("studentenrollment"))
                continue; // Only add students

            UserEnrollment a = new UserEnrollment();

            User_info mappedUserInfo = userInfoRepository.findByEmail(incoming.getUser().getEmail());
            if (mappedUserInfo == null)
                continue; // User is not signed up to the app.
            User mappedUser = userRespository.findById(mappedUserInfo.getUserId())
                    .orElseThrow(() -> {
                        log.error("Failed to add student: User ID {} not found in database",
                                mappedUserInfo.getUserId());

                        return new EntityNotFoundException("User not found with id: " + mappedUserInfo.getUserId());
                    });

            a.setCanvasId(incoming.getId());
            a.setUser(mappedUser);
            a.setCourse(course);
            a.setType(incoming.getType());
            // Could potentially add a MVP Hack to automatically make everyone an active
            // user.
            // but this reflects what it should actually look like if no other enrollment
            // options are
            // available.
            if (incoming.getEnrollment_state().equalsIgnoreCase("active")) {
                a.setCurrentlyEnrolled(true);
            } else {
                a.setCurrentlyEnrolled(false);
            }
            a.setUpdatedAt(incoming.getUpdatedAt().toLocalDateTime());
            a.setCreatedAt(incoming.getCreatedAt().toLocalDateTime());

            UserEnrollment present = dbMap.get(incoming.getId());

            if (present == null) {
                userEnrollmentReposistory.save(a);
            } else if (a.getUpdatedAt().isAfter(present.getUpdatedAt())) {
                present.setCurrentlyEnrolled(a.getCurrentlyEnrolled());
                present.setUpdatedAt(a.getUpdatedAt());
                userEnrollmentReposistory.save(present);
            }

        }
    }
}
