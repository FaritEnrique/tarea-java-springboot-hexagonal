package com.faritespinoza.tarea.hexagonal.application.service;

import com.faritespinoza.tarea.hexagonal.application.port.output.UserOutputPort;
import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserOutputPort userOutputPort;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .name("John")
                .apellidoPaterno("Doe")
                .email("john.doe@example.com")
                .password("password123")
                .dni("12345678")
                .build();
    }

    @Test
    void testCreateUser_Success() {
        when(userOutputPort.findByEmail(user.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(user.getPassword())).thenReturn("encodedPassword");
        when(userOutputPort.save(any(User.class))).thenAnswer(invocation -> {
            User userToSave = invocation.getArgument(0);
            userToSave.setId(1L);
            return userToSave;
        });

        User createdUser = userService.createUser(user);

        assertNotNull(createdUser);
        assertEquals(1L, createdUser.getId());
        assertEquals("encodedPassword", createdUser.getPassword());
        assertEquals(Role.USER, createdUser.getRole());
        verify(userOutputPort).findByEmail(user.getEmail());
        verify(passwordEncoder).encode("password123");
        verify(userOutputPort).save(any(User.class));
    }

    @Test
    void testCreateUser_EmailAlreadyExists() {
        when(userOutputPort.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            userService.createUser(user)
        );

        assertEquals("El email proporcionado ya está en uso.", exception.getMessage());
        verify(userOutputPort).findByEmail(user.getEmail());
        verify(passwordEncoder, never()).encode(any());
        verify(userOutputPort, never()).save(any());
    }

    @Test
    void testCreateUser_InvalidDni() {
        user.setDni("123");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> userService.createUser(user)
        );

        assertEquals("El DNI no es válido.", exception.getMessage());
        verify(userOutputPort, never()).findByEmail(any());
        verify(userOutputPort, never()).save(any());
    }
    
    @Test
    void testCreateUser_NullEmail() {
        user.setEmail(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            userService.createUser(user)
        );

        assertEquals("Email y Contraseña son obligatorios.", exception.getMessage());
        verify(userOutputPort, never()).findByEmail(any());
        verify(userOutputPort, never()).save(any());
    }
}
