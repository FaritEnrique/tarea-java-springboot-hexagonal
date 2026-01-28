package com.faritespinoza.tarea.hexagonal.application.service;

import com.faritespinoza.tarea.hexagonal.application.port.output.UserOutputPort;
import com.faritespinoza.tarea.hexagonal.domain.model.Role;
import com.faritespinoza.tarea.hexagonal.domain.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserOutputPort userOutputPort;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .name("Farit")
                .apellidoPaterno("Espinoza")
                .apellidoMaterno("Tuesta")
                .edad(30)
                .dni("12345678")
                .numeroTelefonico("987654321")
                .email("test@example.com")
                .password("plain-password")
                .role(null) // Role null al inicio para probar asignación
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testCreateUser_FirstUserWithoutAuthentication_BecomesAdmin() {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(null);

        when(userOutputPort.count()).thenReturn(0L);
        when(userOutputPort.findByEmail(user.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plain-password")).thenReturn("hashed");

        User created = userService.createUser(user);

        assertEquals(Role.ADMIN, created.getRole(), "El primer usuario debe ser ADMIN");
        assertEquals("hashed", created.getPassword());
        verify(userOutputPort).save(any(User.class));
    }

    @Test
    void testCreateUser_NullEmailThrowsException() {
        // Simulamos contexto admin para pasar la validación de seguridad inicial
        mockAdminContext();
        
        user.setEmail(null);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );

        assertEquals("Email y Contraseña son obligatorios.", ex.getMessage());
        verify(userOutputPort, never()).findByEmail(any());
        verify(userOutputPort, never()).save(any());
    }

    @Test
    void testCreateUser_MissingPassword_ShouldThrow() {
        mockAdminContext();
        user.setPassword(null);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );

        assertEquals("Email y Contraseña son obligatorios.", ex.getMessage());
        verify(userOutputPort, never()).save(any());
    }

    @Test
    void testCreateUser_EmailAlreadyExists_ShouldThrow() {
        mockAdminContext();
        
        when(userOutputPort.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );

        assertEquals("El email proporcionado ya está en uso.", ex.getMessage());
        verify(userOutputPort, never()).save(any());
    }

    @Test
    void testCreateUser_NotFirstUser_ShouldBeUser() {

        mockAdminContext();

        when(userOutputPort.findByEmail(user.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plain-password")).thenReturn("hashed");

        User created = userService.createUser(user);

        assertEquals(Role.USER, created.getRole(), "Si no es el primer usuario, debe ser USER por defecto");
        assertEquals("hashed", created.getPassword());
        verify(userOutputPort).save(any(User.class));
    }

    @Test
    void testCreateUser_WithNewFields_ShouldPass() {
        mockAdminContext();
        
        when(userOutputPort.findByEmail(user.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plain-password")).thenReturn("hashed");

        User created = userService.createUser(user);

        assertEquals("Espinoza", created.getApellidoPaterno());
        assertEquals("Tuesta", created.getApellidoMaterno());
        assertEquals(30, created.getEdad());
        assertEquals("12345678", created.getDni());
        assertEquals("987654321", created.getNumeroTelefonico());
    }

    @Test
    void testFindByDni_DelegatesToOutputPort() {
        when(userOutputPort.findByDni("12345678")).thenReturn(Optional.of(user));

        Optional<User> result = userService.findByDni("12345678");

        assertTrue(result.isPresent());
        assertEquals("12345678", result.get().getDni());
        verify(userOutputPort).findByDni("12345678");
    }

    @Test
    void testFindByDni_NotFound() {
        when(userOutputPort.findByDni("00000000")).thenReturn(Optional.empty());

        Optional<User> result = userService.findByDni("00000000");

        assertFalse(result.isPresent());
        verify(userOutputPort).findByDni("00000000");
    }

    @Test
    void testFindByApellidoPaterno_DelegatesToOutputPort() {
        when(userOutputPort.findByApellidoPaterno("Espinoza"))
                .thenReturn(List.of(user));

        List<User> result = userService.findByApellidoPaterno("Espinoza");

        assertEquals(1, result.size());
        assertEquals("Espinoza", result.get(0).getApellidoPaterno());
        verify(userOutputPort).findByApellidoPaterno("Espinoza");
    }

    @Test
    void testFindByApellidoPaterno_EmptyList() {
        when(userOutputPort.findByApellidoPaterno("Inexistente"))
                .thenReturn(List.of());

        List<User> result = userService.findByApellidoPaterno("Inexistente");

        assertTrue(result.isEmpty());
        verify(userOutputPort).findByApellidoPaterno("Inexistente");
    }

    @Test
    void testFindUsersYoungerThan_DelegatesToOutputPort() {
        User young1 = User.builder().edad(20).build();
        User young2 = User.builder().edad(25).build();

        when(userOutputPort.findUsersYoungerThan(30))
                .thenReturn(List.of(young1, young2));

        List<User> result = userService.findUsersYoungerThan(30);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(u -> u.getEdad() < 30));
        verify(userOutputPort).findUsersYoungerThan(30);
    }

    @Test
    void testFindUsersYoungerThan_NoResults() {
        when(userOutputPort.findUsersYoungerThan(10))
                .thenReturn(List.of());

        List<User> result = userService.findUsersYoungerThan(10);

        assertTrue(result.isEmpty());
        verify(userOutputPort).findUsersYoungerThan(10);
    }

    private void mockAdminContext() {
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("adminUser");

        doReturn(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
            .when(authentication).getAuthorities();
    }
}