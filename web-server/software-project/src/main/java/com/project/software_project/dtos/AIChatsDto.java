package com.project.software_project.dtos;

import lombok.Data;

public class AIChatsDto {
    
    @Data
    public static class AiGuidedChatRequest {
        private String mode;
        private String message;
    }

    @Data
    public static class AiGuidedChatResponse {
        private String message;
    }
}
