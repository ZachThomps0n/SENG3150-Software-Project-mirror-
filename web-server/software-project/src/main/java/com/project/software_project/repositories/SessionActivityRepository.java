package com.project.software_project.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.software_project.entities.SessionActivity;

@Repository
public interface SessionActivityRepository extends JpaRepository<SessionActivity, Long> {

    List<SessionActivity> findByStudySession_SessionIdOrderByActivityOrderAsc(Long sessionId);
}