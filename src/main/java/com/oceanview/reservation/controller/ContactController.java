package com.oceanview.reservation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/contact")
@CrossOrigin(origins = "*")
public class ContactController {

    @PostMapping
    public ResponseEntity<?> submitContact(@RequestBody Map<String, String> payload) {
        String name = payload.getOrDefault("name", "").trim();
        String email = payload.getOrDefault("email", "").trim();
        String message = payload.getOrDefault("message", "").trim();

        if (name.isEmpty() || email.isEmpty() || message.isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Name, email and message are required");
            return ResponseEntity.badRequest().body(error);
        }

        // For now just log the contact message on the backend.
        System.out.printf("New contact message from %s <%s>:%n%s%n", name, email, message);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Your message has been received. We will get back to you soon.");
        return ResponseEntity.ok(response);
    }
}


