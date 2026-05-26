package com.abpulse.service;

import com.abpulse.dto.AuthResponse;
import com.abpulse.dto.LoginRequest;
import com.abpulse.dto.RegisterRequest;
import com.abpulse.exception.BadRequestException;
import com.abpulse.exception.UnauthorizedException;
import com.abpulse.model.User;
import com.abpulse.model.UserSession;
import com.abpulse.repository.UserRepository;
import com.abpulse.repository.UserSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service for handling registration, login, logout, and session validation.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private static final long SESSION_EXPIRY_HOURS = 24;

    public AuthResponse register(RegisterRequest request) {
        String username = request.getUsername().trim().toLowerCase();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new BadRequestException("Username is already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email is already registered");
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);
        UserSession session = createSession(savedUser);

        return AuthResponse.builder()
                .token(session.getToken())
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        String username = request.getUsername().trim().toLowerCase();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        // Delete any old sessions for the user to maintain single active session
        userSessionRepository.deleteByUserId(user.getId());

        UserSession session = createSession(user);

        return AuthResponse.builder()
                .token(session.getToken())
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    public void logout(String token) {
        userSessionRepository.deleteByToken(token);
    }

    public AuthResponse validateSession(String token) {
        UserSession session = userSessionRepository.findByToken(token)
                .orElseThrow(() -> new UnauthorizedException("Session is invalid or expired"));

        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            userSessionRepository.delete(session);
            throw new UnauthorizedException("Session has expired");
        }

        User user = userRepository.findById(session.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User associated with this session no longer exists"));

        return AuthResponse.builder()
                .token(session.getToken())
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    private UserSession createSession(User user) {
        UserSession session = UserSession.builder()
                .token(UUID.randomUUID().toString())
                .userId(user.getId())
                .username(user.getUsername())
                .expiresAt(LocalDateTime.now().plusHours(SESSION_EXPIRY_HOURS))
                .createdAt(LocalDateTime.now())
                .build();
        return userSessionRepository.save(session);
    }
}
