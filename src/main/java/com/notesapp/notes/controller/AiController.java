package com.notesapp.notes.controller;

import com.notesapp.notes.dto.AIRequest;
import com.notesapp.notes.service.AIService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/ai")
public class AiController {

    private final AIService aiService;

    public AiController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping
    public ResponseEntity<String> getAIResponse(
            @RequestBody AIRequest aiRequest
    ) {

        String response = aiService.getAIResponse(aiRequest);

        return ResponseEntity.ok(response);
    }
}