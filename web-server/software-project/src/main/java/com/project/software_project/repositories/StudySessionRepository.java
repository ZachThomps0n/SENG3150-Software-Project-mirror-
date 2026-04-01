package com.project.software_project.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.software_project.entities.StudySession;
import com.project.software_project.entities.User;

@Repository
public interface StudySessionRepository extends JpaRepository<StudySession, Long> {
<<<<<<< HEAD
=======
    // List<StudySession> findByUserAndIsTemplate(User user, Boolean isTemplate);
>>>>>>> 54e89e8 (Adjust study sessions to better suite our requirements and defintions, and save AI suggesstions into the DB)

    List<StudySession> findByUser(User user);

    List<StudySession> findByUserOrderByStartedAtDesc(User user);

    List<StudySession> findByUserAndStatus(User user, String status);

    List<StudySession> findByPlanId(Long planId);
}