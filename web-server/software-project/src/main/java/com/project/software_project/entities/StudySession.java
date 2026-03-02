package com.project.software_project.entities;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "study_sessions", catalog = "user_information")
public class StudySession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "session_id")
    private Long id;

    // Link to your existing User entity
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "name", nullable = false)
    private String name;

    // Optional description / notes
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "session_date")
    private LocalDate sessionDate;

    @Column(name = "start_time")
    private LocalTime startTime;

    // Total planned duration in minutes
    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    // Simple comma-separated subjects/topics for now
    @Column(name = "subjects")
    private String subjects;

    // Reusability/template flags
    @Column(name = "is_template")
    private Boolean isTemplate = false;

    // If this session was created from a template, store the template id
    @Column(name = "template_source_id")
    private Long templateSourceId;
}
