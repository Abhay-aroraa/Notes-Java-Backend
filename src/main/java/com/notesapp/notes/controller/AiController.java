package com.notesapp.notes.controller;

import com.notesapp.notes.dto.AIRequest;
import com.notesapp.notes.service.AIService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private static final Logger logger =
            LoggerFactory.getLogger(AiController.class);

    private final AIService aiService;

    public AiController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping
    public ResponseEntity<String> getAIResponse(
            @RequestBody AIRequest aiRequest
    ) {
        logger.info("Received AI request");

        String response = aiService.getAIResponse(aiRequest);

        logger.info("AI response generated successfully");

        return ResponseEntity.ok(response);
    }
}