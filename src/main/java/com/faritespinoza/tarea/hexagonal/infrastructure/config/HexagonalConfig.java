package com.faritespinoza.tarea.hexagonal.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class HexagonalConfig {

    // Los beans de UserUseCase y AuthUseCase ya no se definen aquí.
    // Spring los encontrará automáticamente porque están anotados con @Service.

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
