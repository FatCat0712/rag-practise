package com.eddie.research.ai_research.user.service;

import com.eddie.research.ai_research.common.ApiException;
import com.eddie.research.ai_research.common.ErrorCode;
import com.eddie.research.ai_research.security.JwtService;
import com.eddie.research.ai_research.user.CommonPasswords;
import com.eddie.research.ai_research.user.dto.AuthResponse;
import com.eddie.research.ai_research.user.dto.LoginRequest;
import com.eddie.research.ai_research.user.dto.RegisterRequest;
import com.eddie.research.ai_research.user.dto.UserResponse;
import com.eddie.research.ai_research.user.model.User;
import com.eddie.research.ai_research.user.model.UserStatus;
import com.eddie.research.ai_research.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) throws Exception {
        String email = request.email().trim().toLowerCase();
        if(userRepository.existsByEmail(email)) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "An account with this email already exist");
        }

        if(CommonPasswords.LIST.contains(request.password().toLowerCase())) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "That password is too common - choose another one");
        }

        String passwordHash = passwordEncoder.encode(request.password());

        User user = User.register(
                email,
                passwordHash,
                request.fullName()
        );

        user = userRepository.save(user);
        return toAuthResponse(user) ;
    }

    public AuthResponse login(LoginRequest request) throws Exception {
        String email = request.email().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if(!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if(user.getStatus() == UserStatus.SUSPEND) {
            throw new Exception("This account has been suspended");
        }

        return toAuthResponse(user);
    }


    private AuthResponse toAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(
                user.getId(),
                user.getEmail(),
                user.getRole().toString()
        );

        return new AuthResponse(
                accessToken, UserResponse.from(user)
        );
    }
}
