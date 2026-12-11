package com.eddie.research.ai_research.user.controller;

import com.eddie.research.ai_research.common.ApiResponse;
import com.eddie.research.ai_research.user.dto.AuthResponse;
import com.eddie.research.ai_research.user.dto.LoginRequest;
import com.eddie.research.ai_research.user.dto.RegisterRequest;
import com.eddie.research.ai_research.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request
    ) throws Exception {
        AuthResponse authResponse = authService.register(request);
        return ResponseEntity.ok(
                ApiResponse.ok(authResponse)
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) throws Exception {
        AuthResponse authResponse = authService.login(request);
        return ResponseEntity.ok(
                ApiResponse.ok(authResponse)
        );
    }
}
