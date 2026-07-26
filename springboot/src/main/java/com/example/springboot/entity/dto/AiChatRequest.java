package com.example.springboot.entity.dto;

import lombok.Data;

@Data
public class AiChatRequest {
    private String sessionId;
    private String message;
}