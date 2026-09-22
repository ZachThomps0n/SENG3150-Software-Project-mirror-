package com.project.software_project;

import com.project.software_project.dtos.ReflectionRequest;
import com.project.software_project.dtos.ReflectionResponse;
import com.project.software_project.entities.Reflection;
import com.project.software_project.entities.User;
import com.project.software_project.repositories.ReflectionRepository;
import com.project.software_project.repositories.UserRepository;
import com.project.software_project.service.ReflectionService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReflectionServiceTest {

    @Mock
    private ReflectionRepository reflectionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReflectionService reflectionService;

     // Unit test (mocked dependencies): valid input is saved and mapped to a ReflectionResponse correctly.
    @Test
    void saveReflection_withValidInput_savesAndReturnsResponse() {
        User user = new User();
        user.setUserId(1L);

        ReflectionRequest request = new ReflectionRequest();
        request.setUserId(1L);
        request.setFocusRating(4);
        request.setEnergyLevel("Medium");
        request.setWorkedWell("Practice questions helped");
        request.setImproveNext("Shorter blocks");

        Reflection saved = Reflection.builder()
                .reflectionId(10L)
                .user(user)
                .focusRating(4)
                .energyLevel("Medium")
                .workedWell("Practice questions helped")
                .improveNext("Shorter blocks")
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(reflectionRepository.save(any(Reflection.class))).thenReturn(saved);

        ReflectionResponse result = reflectionService.saveReflection(request);

        assertNotNull(result);
        assertEquals(10L, result.getReflectionId());
        assertEquals(4, result.getFocusRating());
        assertEquals("Medium", result.getEnergyLevel());
    }

    // Unit test (mocked dependencies): a userId that doesn't exist in the repository causes saveReflection to throw, rather than saving anyway.
    @Test
    void saveReflection_withUserNotFound_throwsException() {
        ReflectionRequest request = new ReflectionRequest();
        request.setUserId(999L);

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reflectionService.saveReflection(request));
    }

    // Unit test (mocked dependencies): getUserReflections returns a list of ReflectionResponse objects mapped from the repository's Reflection entities.
    @Test
    void getUserReflections_returnsReflectionsForUser() {
    User user = new User();
    user.setUserId(1L);

    Reflection reflection = Reflection.builder()
            .reflectionId(10L)
            .user(user)
            .focusRating(4)
            .energyLevel("Medium")
            .createdAt(LocalDateTime.now())
            .build();

    when(reflectionRepository.findByUserUserIdOrderByCreatedAtDesc(1L))
            .thenReturn(List.of(reflection));

    List<ReflectionResponse> result = reflectionService.getUserReflections(1L);

    assertEquals(1, result.size());
    assertEquals(10L, result.get(0).getReflectionId());
}

    // NOTE: @Valid on the controller handles rejection before ReflectionService
    // is ever called, so out-of-range focusRating/energyLevel can't reach the
    // service layer in normal operation. That rejection path is covered by the
    // acceptance test instead in ReflectionControllerTest.
}