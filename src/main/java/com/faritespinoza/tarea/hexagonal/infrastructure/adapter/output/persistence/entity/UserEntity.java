package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Campos existentes
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false, length = 100)
    private String apellidoPaterno;
    @Column(length = 100)
    private String apellidoMaterno;
    private Integer edad;
    @Column(nullable = false, length = 150)
    private String email;
    private String password;

    @Column(unique = true, nullable = false, length = 8)
    private String dni;

    @Column(length = 12)
    private String numeroTelefonico;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Column(name = "role_name", nullable = false, length = 10)
    private String roleName;
}