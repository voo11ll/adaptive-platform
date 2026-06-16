package com.example.learningplatform.dto;

public record AuthResponse(
        String token,
        String userId,
        String email,
        String fullName,
        String role
) {
}
