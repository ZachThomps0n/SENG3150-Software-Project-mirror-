package com.project.software_project.entities;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "session_activities", catalog = "user_information")
public class SessionActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "session_activity_id")
    private Long sessionActivityId;

    @ManyToOne
    @JoinColumn(name = "session_id", nullable = false)
    private StudySession studySession;

    @Column(name = "activity_name", nullable = false)
    private String activityName;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "activity_order", nullable = false)
    private Integer activityOrder;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Builder.Default
    @Column(name = "is_completed", nullable = false)
    private Boolean isCompleted = false;

    @PrePersist
    public void prePersist() {
        if (isCompleted == null) {
            isCompleted = false;
        }
    }
}