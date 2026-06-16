package com.example.learningplatform.service;

import com.example.learningplatform.dto.AuthResponse;
import com.example.learningplatform.dto.LoginRequest;
import com.example.learningplatform.dto.RegisterRequest;
import com.example.learningplatform.entity.AppUser;
import com.example.learningplatform.entity.UserRole;
import com.example.learningplatform.repository.AppUserRepository;
import com.example.learningplatform.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (appUserRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Пользователь с таким email уже зарегистрирован");
        }
        if (request.password() == null || request.password().length() < 8) {
            throw new IllegalArgumentException("Пароль должен содержать минимум 8 символов");
        }

        AppUser user = new AppUser();
        user.setEmail(email);
        user.setFullName(request.fullName());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(appUserRepository.count() == 0 ? UserRole.ADMIN : UserRole.STUDENT);
        AppUser saved = appUserRepository.save(user);
        return response(saved);
    }

    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        return response(user);
    }

    private AuthResponse response(AppUser user) {
        return new AuthResponse(jwtService.generate(user), user.getId(), user.getEmail(), user.getFullName(), user.getRole().name());
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email обязателен");
        }
        return email.trim().toLowerCase();
    }
}
