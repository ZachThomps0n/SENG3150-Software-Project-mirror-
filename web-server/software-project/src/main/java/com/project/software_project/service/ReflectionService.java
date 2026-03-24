package com.project.software_project.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.project.software_project.dtos.ReflectionRequest;
import com.project.software_project.dtos.ReflectionResponse;
import com.project.software_project.entities.Reflection;
import com.project.software_project.entities.User;
import com.project.software_project.repositories.ReflectionRepository;
import com.project.software_project.repositories.UserRepository;

@Service
public class ReflectionService {

    private final ReflectionRepository reflectionRepository;
    private final UserRepository userRepository;

    public ReflectionService(ReflectionRepository reflectionRepository, UserRepository userRepository) {
        this.reflectionRepository = reflectionRepository;
        this.userRepository = userRepository;
    }

    public ReflectionResponse saveReflection(ReflectionRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Reflection reflection = Reflection.builder()
                .user(user)
                .focusRating(request.getFocusRating())
                .energyLevel(request.getEnergyLevel())
                .workedWell(request.getWorkedWell())
                .improveNext(request.getImproveNext())
                .notes(request.getNotes())
                .build();

        Reflection saved = reflectionRepository.save(reflection);

        return mapToResponse(saved);
    }

    public List<ReflectionResponse> getUserReflections(Long userId) {
        return reflectionRepository.findByUserUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private ReflectionResponse mapToResponse(Reflection reflection) {
        return ReflectionResponse.builder()
                .reflectionId(reflection.getReflectionId())
                .userId(reflection.getUser().getUserId())
                .focusRating(reflection.getFocusRating())
                .energyLevel(reflection.getEnergyLevel())
                .workedWell(reflection.getWorkedWell())
                .improveNext(reflection.getImproveNext())
                .notes(reflection.getNotes())
                .createdAt(reflection.getCreatedAt())
                .build();
    }
}