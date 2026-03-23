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

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "course_code", nullable = false)
    private String courseCode;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "session_date")
    private LocalDate sessionDate;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "focus_minutes")
    private Integer focusMinutes;

    @Column(name = "break_minutes")
    private Integer breakMinutes;

    @Column(name = "subjects")
    private String subjects;

    @Column(name = "is_template")
    private Boolean isTemplate = false;

    @Column(name = "template_source_id")
    private Long templateSourceId;
}