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
                        // 1. Permite acceso libre a la ruta de autenticación (Login)
                        .requestMatchers("/api/auth/**").permitAll()
                        
                        // 2. Permite acceso al endpoint de creación. 
                        // La seguridad real (Bootstrap vs Admin) se maneja en el Servicio (UserServiceImpl).
                        .requestMatchers(HttpMethod.POST, "/api/users").permitAll()
                        
                        // 3. Reglas para la Tarea: Búsqueda por apellido paterno y dni (solo ADMIN)
                        .requestMatchers("/api/users/search-dni/**").hasRole("ADMIN")
                        .requestMatchers("/api/users/search-apellido/**").hasRole("ADMIN")
                        
                        // 4. Regla para la Tarea: Búsqueda por edad (solo MONITOR)
                        .requestMatchers("/api/users/search-younger/**").hasRole("MONITOR")
                        
                        // 5. Otras rutas CRUD de users requieren autenticación
                        .requestMatchers("/api/users/**").hasAnyRole("USER", "ADMIN", "MONITOR")
                        
                        // 6. Cualquier otra petición requiere autenticación
                        .anyRequest().authenticated()
                )
                .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}