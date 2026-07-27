package com.notesapp.notes.service;

import com.notesapp.notes.exception.AIServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class AIService {

    private static final Logger logger = LoggerFactory.getLogger(AIService.class);

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.6-flash:generateContent";

    public String getAIResponse(String text, String type) {

        logger.info("Sending {} request to Gemini", type);

        String prompt = buildPrompt(type, text);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-goog-api-key", apiKey);

        Map<String, Object> requestBody = Map.of(

                "systemInstruction", Map.of(
                        "parts", List.of(
                                Map.of(
                                        "text",
                                        "You are an AI assistant for a Notes application. Follow the user's request exactly. Return only the requested output without explanations."
                                )
                        )
                ),

                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                )
        );

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(requestBody, headers);

        try {

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(API_URL, request, Map.class);

            if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
                throw new AIServiceException("Gemini returned an empty response.");
            }

            Map<String, Object> body = response.getBody();

            List<Map<String, Object>> candidates =
                    (List<Map<String, Object>>) body.get("candidates");

            if (candidates == null || candidates.isEmpty()) {
                throw new AIServiceException("No candidates returned.");
            }

            Map<String, Object> content =
                    (Map<String, Object>) candidates.get(0).get("content");

            List<Map<String, Object>> parts =
                    (List<Map<String, Object>>) content.get("parts");

            if (parts == null || parts.isEmpty()) {
                throw new AIServiceException("No text returned.");
            }

            return parts.get(0).get("text").toString().trim();

        } catch (HttpClientErrorException e) {

            logger.error("Gemini API Error: {}", e.getResponseBodyAsString());

            throw new AIServiceException(
                    "Gemini API Error: " + e.getResponseBodyAsString(),
                    e
            );

        } catch (Exception e) {

            logger.error("Unexpected error", e);

            throw new AIServiceException(
                    "Unexpected error while contacting Gemini.",
                    e
            );
        }
    }

    private String buildPrompt(String type, String text) {

        switch (type.toUpperCase()) {

            case "TITLE":
                return """
                        Generate a concise title for the following note.

                        Rules:
                        - Maximum 6 words
                        - No quotation marks
                        - No explanation
                        - Return ONLY the title

                        Note:
                        """ + text;

            case "SUMMARY":
                return """
                        Summarize the following note.

                        Rules:
                        - 3-5 sentences
                        - Preserve key information
                        - Do not repeat ideas
                        - Return ONLY the summary

                        Note:
                        """ + text;

            case "BULLETS":
                return """
                        Convert the following note into bullet points.

                        Rules:
                        - Use bullet points only
                        - Keep important information
                        - Do not add new facts
                        - Return ONLY bullet points

                        Note:
                        """ + text;

            default:
                return text;
        }
    }
}
