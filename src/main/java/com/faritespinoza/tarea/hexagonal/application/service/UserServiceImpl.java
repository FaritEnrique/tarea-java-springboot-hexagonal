package com.faritespinoza.tarea.hexagonal.application.service;

import com.faritespinoza.tarea.hexagonal.application.port.input.UserUseCase;
import com.faritespinoza.tarea.hexagonal.application.port.output.UserOutputPort;
import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.domain.model.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserUseCase {

    private final UserOutputPort userOutputPort;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User createUser(User user) {
        // Lógica de "Inicialización Segura" (Bootstrap)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isAuthenticated = authentication != null && authentication.isAuthenticated() &&
                                 !authentication.getPrincipal().equals("anonymousUser");

        if (!isAuthenticated) {
            long userCount = userOutputPort.count();
            if (userCount > 0) {
                log.warn("Intento de creación de usuario anónimo cuando ya existen usuarios.");
                throw new AccessDeniedException("No se pueden crear usuarios sin autenticación si el sistema ya ha sido inicializado.");
            }
            log.info("Sistema vacío detectado. Permitiendo creación del primer usuario administrador.");
            // Forzamos que el primer usuario sea ADMIN para garantizar acceso futuro
            user.setRole(Role.ADMIN);
        } else {
            // Si está autenticado, verificamos que sea ADMIN
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            if (!isAdmin) {
                throw new AccessDeniedException("Solo los administradores pueden crear nuevos usuarios.");
            }
        }

        // Validaciones de negocio normales
        if (user.getEmail() == null || user.getPassword() == null) {
            log.error("Email y Password son requeridos para la creación de usuario");
            throw new IllegalArgumentException("Email y Contraseña son obligatorios.");
        }

        if (!user.hasValidDni()) {
            throw new IllegalArgumentException("El DNI no es válido.");
        }

        if (userOutputPort.findByEmail(user.getEmail()).isPresent()) {
            log.warn("Intenta crear un usuario con correo electrónico existente: {}", user.getEmail());
            throw new IllegalArgumentException("El email proporcionado ya está en uso.");
        }

        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);

        if (user.getRole() == null) {
            user.setRole(Role.USER);
        }

        log.info("Creando usuario con rol: {}", user.getRole());
        return userOutputPort.save(user);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public Optional<User> findByDni(String dni) {
        log.debug("Finding user by DNI: {}", dni);
        return userOutputPort.findByDni(dni);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> findByApellidoPaterno(String apellidoPaterno) {
        log.debug("Finding users by Apellido Paterno: {}", apellidoPaterno);
        return userOutputPort.findByApellidoPaterno(apellidoPaterno);
    }

    @Override
    @PreAuthorize("hasRole('MONITOR')")
    public List<User> findUsersYoungerThan(Integer age) {
        log.debug("Encontrar usuarios más jóvenes que: {}", age);
        return userOutputPort.findUsersYoungerThan(age);
    }

    @Override
    public Optional<User> findUserById(Long id) {
        return userOutputPort.findById(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userOutputPort.findByEmail(email);
    }
}
