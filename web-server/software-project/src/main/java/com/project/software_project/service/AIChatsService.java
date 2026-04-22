package com.project.software_project.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.project.software_project.dtos.AIChatsDto;
import com.project.software_project.infrastructure.openAI.OpenAIService;
import com.project.software_project.infrastructure.openAI.SessionGenerator;

import org.springframework.web.bind.annotation.RequestBody;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AIChatsService {
    
    @Autowired
    private OpenAIService openAIService;

    private static final Logger log = LoggerFactory.getLogger(SessionGenerator.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ResponseEntity<AIChatsDto.AiGuidedChatResponse> guidedChats(@RequestBody AIChatsDto.AiGuidedChatRequest request) {
        
        String basicResponse = openAIService.guidedChats(request.getMode(), request.getMessage());

        String cleanedResponse;
        if (basicResponse == null) {
            cleanedResponse = "Please make sure the question is study focused.";
        } else {
            cleanedResponse = basicResponse.replace("```json", "").replace("```", "").trim();
        }
        
        try {
            AIChatsDto.AiGuidedChatResponse response = objectMapper.readValue(
                cleanedResponse,
                AIChatsDto.AiGuidedChatResponse.class
            );

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Guided Chat AI Error: ", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }
}
