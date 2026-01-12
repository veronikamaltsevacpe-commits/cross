package com.chat.auth.service;

import com.chat.auth.entity.User;
import com.chat.auth.repository.UserRepository;
import com.chat.auth.security.JwtTokenProvider;
import com.chat.common.dto.AuthRequest;
import com.chat.common.dto.AuthResponse;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final RabbitTemplate rabbitTemplate;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider,
                       RabbitTemplate rabbitTemplate) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.rabbitTemplate = rabbitTemplate;
    }

    public AuthResponse register(AuthRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("User already exists");
        }
        String email = request.getUsername() + "@example.com";
        User user = User.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .email(email)
                .build();
        userRepository.save(user);
        rabbitTemplate.convertAndSend("chat.exchange", "user.registered", request.getUsername());
        return AuthResponse.builder()
                .token(tokenProvider.createToken(request.getUsername()))
                .username(request.getUsername())
                .email(email).build();
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid password");
        }
        return AuthResponse.builder()
                .token(tokenProvider.createToken(user.getUsername()))
                .username(user.getUsername())
                .email(user.getEmail()).build();
    }

    public boolean validateToken(String token) { return tokenProvider.validateToken(token); }
    public String getUsernameFromToken(String token) { return tokenProvider.getUsernameFromToken(token); }
}