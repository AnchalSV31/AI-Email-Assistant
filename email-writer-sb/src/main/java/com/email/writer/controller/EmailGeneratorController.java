package com.email.writer.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.email.writer.dto.EmailRequest;
import com.email.writer.service.EmailGeneratorService;

@RestController
@RequestMapping("/api/email")
@AllArgsConstructor
@CrossOrigin(origins = "*")
public class EmailGeneratorController {

    private final EmailGeneratorService emailGeneratorService;

    @PostMapping("/generate")
    public ResponseEntity<String> generateEmail(@RequestBody EmailRequest emailRequest) {

        if (emailRequest.getEmailContent() == null ||
            emailRequest.getEmailContent().isBlank()) {
            return ResponseEntity.badRequest().body("Email content cannot be empty.");
        }

        String response = emailGeneratorService.generateEmailReply(emailRequest);
        return ResponseEntity.ok(response);
    }
}