package com.project.software_project.entities;

<<<<<<< HEAD
<<<<<<< HEAD
import java.time.LocalDateTime;
import java.util.List;
=======
import java.time.LocalDate;
=======
>>>>>>> d968f80 (Code clean up and comments for key AI methods)
import java.time.LocalDateTime;

import java.util.List;

>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "study_sessions")
public class StudySession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "session_id")
    private Long sessionId;

<<<<<<< HEAD
   // Optional plan association for session templates
    @Column(name = "plan_id")
=======
    @JoinColumn(name = "plan_id")
>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))
    private Long planId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

<<<<<<< HEAD
    @Column(name = "title", nullable = false)
    private String title;

<<<<<<< HEAD
    @Column(name = "status", nullable = false)
    private String status;
=======
    // @Column(name = "course_code", nullable = false)
    // private String courseCode;

=======
>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))
    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;
>>>>>>> 54e89e8 (Adjust study sessions to better suite our requirements and defintions, and save AI suggesstions into the DB)

<<<<<<< HEAD
    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "total_minutes", nullable = false)
    private Integer totalMinutes;

    @OneToMany(mappedBy = "studySession", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SessionActivity> activities;

<<<<<<< HEAD
    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = "ACTIVE";
        }
        if (startedAt == null) {
            startedAt = LocalDateTime.now();
        }
    }
=======
    @Column(name = "duration_minutes")
    private Integer durationMinutes;
=======
    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "start_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "total_minutes", nullable = false)
    private Integer totalMinutes;
>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))

    @OneToMany(mappedBy = "studySession", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SessionActivity> activities;

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = "ACTIVE";
        }
        if(startedAt == null) {
            startedAt = LocalDateTime.now();
        }
    }

<<<<<<< HEAD
    // @Column(name = "subjects")
    // private String subjects;

    // @Column(name = "is_template")
    // private Boolean isTemplate = false;

    // @Column(name = "template_source_id")
    // private Long templateSourceId;
>>>>>>> 54e89e8 (Adjust study sessions to better suite our requirements and defintions, and save AI suggesstions into the DB)
=======
>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))
}