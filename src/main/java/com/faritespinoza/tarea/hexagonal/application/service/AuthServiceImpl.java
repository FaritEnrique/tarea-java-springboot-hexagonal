package com.faritespinoza.tarea.hexagonal.application.service;

import com.faritespinoza.tarea.hexagonal.application.port.input.AuthUseCase;
import com.faritespinoza.tarea.hexagonal.application.port.output.UserOutputPort;
import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.domain.model.dto.AuthResponse;
import com.faritespinoza.tarea.hexagonal.domain.model.dto.LoginRequest;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.faritespinoza.tarea.hexagonal.domain.exception.InvalidUserDataException;
import com.faritespinoza.tarea.hexagonal.domain.exception.UserNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthUseCase {

    private final UserOutputPort userOutputPort;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Attempting login for email: {}", request.getEmail());

        User user = userOutputPort.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed: User not found for email {}", request.getEmail());
                    return new UserNotFoundException("Credenciales inválidas");
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Login failed: Password mismatch for user {}", request.getEmail());
            throw new InvalidUserDataException("Credenciales inválidas");
        }

        String token = jwtTokenProvider.generateToken(user);

        log.info("Login successful for user: {}", user.getEmail());

        return new AuthResponse(token);
    }
}