package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.controller;

import com.faritespinoza.tarea.hexagonal.application.port.input.AuthUseCase;
import com.faritespinoza.tarea.hexagonal.domain.model.dto.AuthResponse;
import com.faritespinoza.tarea.hexagonal.domain.model.dto.LoginRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    private final AuthUseCase authUseCase;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());
        try{
            AuthResponse authResponse = authUseCase.login(request);
            return ResponseEntity.ok(authResponse);
        } catch (Exception e) {
            log.error("Error during login: {}", e.getMessage());
            return ResponseEntity.status(401).body("Credenciales inválidas o error: " + e.getMessage());
        }
    }
}