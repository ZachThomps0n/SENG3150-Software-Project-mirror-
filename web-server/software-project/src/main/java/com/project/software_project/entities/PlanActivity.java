package com.project.software_project.entities;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "plan_activities")
public class PlanActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_activity_id")
    private Long planActivityId;

    @ManyToOne
    @JoinColumn(name = "plan_id", nullable = false)
    private StudyPlan studyPlan;

    @Column(name = "activity_name", nullable = false)
    private String activityName;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "activity_order", nullable = false)
    private Integer activityOrder;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;
}