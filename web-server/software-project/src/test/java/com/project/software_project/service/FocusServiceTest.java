package com.project.software_project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.project.software_project.dtos.FocusStatsResponse;
import com.project.software_project.entities.StudySession;
import com.project.software_project.entities.User;
import com.project.software_project.repositories.StudySessionRepository;
import com.project.software_project.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
public class FocusServiceTest {

    @Mock
    private StudySessionRepository studySessionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FocusService focusService;

    private StudySession completedSession(long id, User user, Integer totalMinutes) {
        return StudySession.builder()
                .sessionId(id)
                .user(user)
                .title("Session " + id)
                .status("COMPLETED")
                .startedAt(LocalDateTime.now())
                .totalMinutes(totalMinutes)
                .build();
    }

    @Test
    void validRequest_getFocusStats() {
        long userId = 1L;

        User user = User.builder()
                .userId(userId)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(studySessionRepository.findByUserAndStatus(user, "COMPLETED"))
                .thenReturn(List.of(
                        completedSession(1L, user, 30),
                        completedSession(2L, user, 60),
                        completedSession(3L, user, 90)));

        FocusStatsResponse response = focusService.getFocusStats(userId);

        assertEquals(3L, response.getTotalSessions());
        assertEquals(180, response.getTotalFocusMinutes());
        assertEquals(60, response.getAverageFocusBlock());
    }

    @Test
    void validRequest_noUserFound() {
        long userId = 1L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        FocusStatsResponse response = focusService.getFocusStats(userId);

        assertEquals(0L, response.getTotalSessions());
        assertEquals(0, response.getTotalFocusMinutes());
        assertEquals(0, response.getAverageFocusBlock());
    }

}
