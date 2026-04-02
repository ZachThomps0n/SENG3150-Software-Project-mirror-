package com.project.software_project.entities;
<<<<<<< HEAD

import jakarta.persistence.*;
import lombok.*;

=======
 
import jakarta.persistence.*;
import lombok.*;
 
>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
<<<<<<< HEAD
@Table(name = "session_activities")
public class SessionActivity {

=======
@Table(name = "session_activities", catalog = "user_information")
public class SessionActivity {
 
>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "session_activity_id")
    private Long sessionActivityId;
<<<<<<< HEAD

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

=======
 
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
 
>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))
    @PrePersist
    public void prePersist() {
        if (isCompleted == null) {
            isCompleted = false;
        }
    }
}