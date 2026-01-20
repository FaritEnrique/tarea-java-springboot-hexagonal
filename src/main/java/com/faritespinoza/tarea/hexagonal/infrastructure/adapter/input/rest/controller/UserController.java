package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.controller;

import com.faritespinoza.tarea.hexagonal.application.port.input.UserUseCase;
import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.dto.UserRequest;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.dto.UserResponse;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.mapper.UserRestMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
@Slf4j
public class UserController {

    private final UserUseCase userUseCase;
    private final UserRestMapper userRestMapper;

    @PostMapping
    // @PreAuthorize("hasRole('ADMIN')") // COMENTADO TEMPORALMENTE PARA CREAR EL PRIMER ADMIN
    public ResponseEntity<UserResponse> createUser(@RequestBody UserRequest request) {
        log.info("Creating user request for email: {}", request.getEmail());

        User newUser = this.userRestMapper.toDomain(request);
        User createdUser = this.userUseCase.createUser(newUser);
        UserResponse response = this.userRestMapper.toResponse(createdUser);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/search/dni/{dni}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> findByDni(@PathVariable String dni) {
        log.info("Searching user by DNI: {}", dni);
        return userUseCase.findByDni(dni)
                .map(user -> ResponseEntity.ok(userRestMapper.toResponse(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search/apellido-paterno/{apellidoPaterno}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> findByApellidoPaterno(@PathVariable String apellidoPaterno) {
        log.info("Searching users by Apellido Paterno: {}", apellidoPaterno);
        List<UserResponse> responses = userUseCase.findByApellidoPaterno(apellidoPaterno).stream()
                .map(userRestMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/search/younger-than/{age}")
    @PreAuthorize("hasRole('MONITOR')")
    public ResponseEntity<List<UserResponse>> findUsersYoungerThan(@PathVariable Integer age) {
        log.info("Searching users younger than age: {}", age);
        List<UserResponse> responses = userUseCase.findUsersYoungerThan(age).stream()
                .map(userRestMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return userUseCase.findUserById(id)
                .map(user -> ResponseEntity.ok(userRestMapper.toResponse(user)))
                .orElse(ResponseEntity.notFound().build());
    }
}
