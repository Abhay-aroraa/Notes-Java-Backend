package com.notesapp.notes.controller;

import com.notesapp.notes.dto.AIRequest;
import com.notesapp.notes.service.AIService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private static final Logger logger = LoggerFactory.getLogger(AiController.class);

    private final AIService aiService;

    public AiController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping
    public ResponseEntity<String> getAIResponse(
            @RequestBody AIRequest aiRequest
    ) {
<<<<<<< HEAD

        String type = request.get("type");
        String text = request.get("text");

        if (type == null || type.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Type is required"));
        }

        if (text == null || text.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Text is required"));
        }

        logger.info("AI Request -> Type: {}", type);

        String response = aiService.getAIResponse(text, type);

        return ResponseEntity.ok(
                Map.of("response", response)
        );
=======


        String response = aiService.getAIResponse(aiRequest);
    return  ResponseEntity.ok(response);

>>>>>>> c961989 (latest ai service fixed)
    }
}
