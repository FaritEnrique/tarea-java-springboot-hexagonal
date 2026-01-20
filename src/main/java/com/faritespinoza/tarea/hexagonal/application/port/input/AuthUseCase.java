package com.faritespinoza.tarea.hexagonal.application.port.input;

import com.faritespinoza.tarea.hexagonal.domain.model.dto.AuthResponse;
import com.faritespinoza.tarea.hexagonal.domain.model.dto.LoginRequest;

public interface AuthUseCase {
    AuthResponse login(LoginRequest request);
}