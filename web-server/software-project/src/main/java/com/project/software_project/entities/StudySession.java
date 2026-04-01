package com.project.software_project.entities;

import java.time.LocalDateTime;
import java.util.List;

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

   // Optional plan association for session templates
    @Column(name = "plan_id")
    private Long planId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "title", nullable = false)
    private String title;

<<<<<<< HEAD
    @Column(name = "status", nullable = false)
    private String status;
=======
    // @Column(name = "course_code", nullable = false)
    // private String courseCode;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;
>>>>>>> 54e89e8 (Adjust study sessions to better suite our requirements and defintions, and save AI suggesstions into the DB)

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

    // @Column(name = "focus_minutes")
    // private Integer focusMinutes;

    @Column(name = "break_minutes")
    private Integer breakMinutes;

    // @Column(name = "subjects")
    // private String subjects;

    // @Column(name = "is_template")
    // private Boolean isTemplate = false;

    // @Column(name = "template_source_id")
    // private Long templateSourceId;
>>>>>>> 54e89e8 (Adjust study sessions to better suite our requirements and defintions, and save AI suggesstions into the DB)
}