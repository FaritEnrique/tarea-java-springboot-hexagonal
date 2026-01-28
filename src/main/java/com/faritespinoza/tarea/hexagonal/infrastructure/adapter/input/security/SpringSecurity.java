package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.security;

import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.security.AuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
public class SpringSecurity {

    private final AuthFilter authFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/api/auth/**").permitAll()

                        // Permitir crear el primer usuario (lógica de bootstrap está en el servicio)
                        .requestMatchers(HttpMethod.POST, "/api/users").permitAll()
                        
                        // Búsquedas según rol (Rutas corregidas)
                        .requestMatchers("/api/users/search/dni/**").hasRole("ADMIN")
                        .requestMatchers("/api/users/search/apellido-paterno/**").hasRole("ADMIN")
                        .requestMatchers("/api/users/search/younger-than/**").hasRole("MONITOR")

                        // Resto de endpoints de usuarios: cualquier rol válido
                        .requestMatchers("/api/users/**").hasAnyRole("USER", "ADMIN", "MONITOR")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}