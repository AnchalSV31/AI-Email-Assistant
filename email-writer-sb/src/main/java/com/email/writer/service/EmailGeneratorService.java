package com.email.writer.service;

import com.email.writer.dto.EmailRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class EmailGeneratorService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailGeneratorService.class);

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    @Value("${ai.mock:false}")
    private boolean mockMode;

    public String generateEmailReply(EmailRequest emailRequest) {

        // 🔥 MOCK MODE ENABLED
        if (mockMode) {
            logger.info("Mock mode enabled. Returning fake AI response.");

            return """
                    Dear Sir/Madam,

                    Thank you for informing me about the delay due to traffic.
                    I appreciate your communication and understanding.

                    Please travel safely and keep me updated.

                    Best regards,
                    Anchal
                    """;
        }

        // 🔥 REAL GEMINI CALL
        String prompt = buildPrompt(emailRequest);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "temperature", 0.7,
                        "topP", 0.9,
                        "maxOutputTokens", 512
                )
        );

        try {

            logger.info("Calling Gemini API...");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    geminiApiUrl + "?key=" + geminiApiKey,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            JsonNode rootNode =
                    objectMapper.readTree(response.getBody());

            return rootNode
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        } 
        catch (Exception e) {
            logger.error("Error calling Gemini API", e);
            return "Error generating email. Please try again later.";
        }
        //FOR TESTING AND GETTING ERROR STACK
        // catch (Exception e) {
        //         e.printStackTrace();
        //         return "Error: " + e.getMessage();
        // }
    }

    private String buildPrompt(EmailRequest emailRequest) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("""
                You are a professional email assistant.
                Generate a clear, polite, and well-structured reply.
                Do NOT generate a subject line.

                """);

        if (emailRequest.getTone() != null &&
                !emailRequest.getTone().isBlank()) {

            prompt.append("Use a ")
                    .append(emailRequest.getTone())
                    .append(" tone.\n\n");
        }

        prompt.append("Original Email:\n");
        prompt.append(emailRequest.getEmailContent());

        return prompt.toString();
    }
}