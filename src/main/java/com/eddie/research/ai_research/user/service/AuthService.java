package com.eddie.research.ai_research.user.service;

import com.eddie.research.ai_research.user.CommonPasswords;
import com.eddie.research.ai_research.user.dto.AuthResponse;
import com.eddie.research.ai_research.user.dto.RegisterRequest;
import com.eddie.research.ai_research.user.dto.UserResponse;
import com.eddie.research.ai_research.user.model.User;
import com.eddie.research.ai_research.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;

    @Transactional
    public AuthResponse register(RegisterRequest request) throws Exception {
        String email = request.email().trim().toLowerCase();
        if(userRepository.existsByEmail(email)) {
            throw new Exception("An account with this email already exist");
        }

        if(CommonPasswords.LIST.contains(request.password().toLowerCase())) {
            throw new Exception("That password is too common - choose another one");
        }

        User user = User.register(
                email,
                request.password(),
                request.fullName()
        );

        user = userRepository.save(user);
        return toAuthResponse(user) ;
    }

    private AuthResponse toAuthResponse(User user) {
        return new AuthResponse(
                "dummy access token", UserResponse.from(user)
        );
    }
}
