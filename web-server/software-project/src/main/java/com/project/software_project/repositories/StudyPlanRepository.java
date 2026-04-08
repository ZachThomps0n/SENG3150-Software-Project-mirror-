package com.project.software_project.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.software_project.entities.StudyPlan;
import com.project.software_project.entities.User;

public interface StudyPlanRepository extends JpaRepository<StudyPlan, Long> {
    List<StudyPlan> findByUserOrderByCreatedAtDesc(User user);
}