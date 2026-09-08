package com.project.software_project.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.project.software_project.dtos.FocusStatsResponse;
import com.project.software_project.entities.StudySession;
import com.project.software_project.entities.User;
import com.project.software_project.repositories.StudySessionRepository;
import com.project.software_project.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FocusService {

    private final StudySessionRepository studySessionRepository;
    private final UserRepository userRepository;

    public FocusStatsResponse getFocusStats(Long userId) {
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return FocusStatsResponse.builder()
                    .totalSessions(0L)
                    .totalFocusMinutes(0.0)
                    .averageFocusBlock(0.0)
                    .build();
        }

        List<StudySession> completedSessions =
                studySessionRepository.findByUserAndStatus(user, "COMPLETED");

        long totalSessions = completedSessions.size();

        double totalFocusMinutes = completedSessions.stream()
                .mapToDouble(session -> session.getTotalMinutes() != null ? session.getTotalMinutes() : 0)
                .sum();

        double averageFocusBlock = totalSessions == 0
                ? 0.0
                : totalFocusMinutes / totalSessions;

        return FocusStatsResponse.builder()
                .totalSessions(totalSessions)
                .totalFocusMinutes(totalFocusMinutes)
                .averageFocusBlock(averageFocusBlock)
                .build();
    }
}