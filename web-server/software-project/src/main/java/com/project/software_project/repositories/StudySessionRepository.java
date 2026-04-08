package com.project.software_project.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.software_project.entities.StudySession;
import com.project.software_project.entities.User;

@Repository
public interface StudySessionRepository extends JpaRepository<StudySession, Long> {

    List<StudySession> findByUser(User user);

    List<StudySession> findByUserOrderByStartedAtDesc(User user);

    List<StudySession> findByUserAndStatus(User user, String status);

    List<StudySession> findByPlanId(Long planId);

   long countByPlanId(Long planId);

    long countByPlanIdAndStatus(Long planId, String status);
    
}