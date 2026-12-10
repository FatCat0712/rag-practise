package com.eddie.research.ai_research.user.dto;

public record AuthResponse(
        String accessToken,
        UserResponse user
) {
}
