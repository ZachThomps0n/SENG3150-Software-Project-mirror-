package com.project.software_project.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import jakarta.persistence.Table;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
@Entity
// @Table(name = "course_content", catalog = "assignments")
@Table(name = "assignments")
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "assignment_id")
    private Long assignmentId;

    @Column(name = "canvas_id")
    private Long canvasId;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;

    @Column(name = "assessment_name")
    private String assessmentName;

    @Column(name = "weighting")
    private Long weighting;

    @Column(name = "due_date")
    private LocalDateTime due_date;

    @Column(name = "unlock_at")
    private LocalDateTime unlock_at;

    @Column(name = "lock_at")
    private LocalDateTime lock_at;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
