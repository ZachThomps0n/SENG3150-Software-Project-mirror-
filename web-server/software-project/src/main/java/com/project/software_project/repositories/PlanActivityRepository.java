package com.project.software_project.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.software_project.entities.PlanActivity;

public interface PlanActivityRepository extends JpaRepository<PlanActivity, Long> {
    List<PlanActivity> findByStudyPlan_PlanIdOrderByActivityOrderAsc(Long planId);
}