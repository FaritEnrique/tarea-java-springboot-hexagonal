package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.dto;

import com.faritespinoza.tarea.hexagonal.domain.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String dni;
    private Integer edad;
    private String numeroTelefonico;
    private String email;
    private Role role;
}
