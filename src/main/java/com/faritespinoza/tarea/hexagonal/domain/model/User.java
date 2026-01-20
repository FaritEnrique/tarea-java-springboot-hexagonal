package com.faritespinoza.tarea.hexagonal.domain.model;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {

    private Long id;
    private String name;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private Integer edad;
    private String numeroTelefonico;
    private String email;
    private String password;
    private String dni;
    private Role role;
    @Builder.Default
    private boolean enabled = true;

    public boolean hasValidDni() {
        if (dni == null || dni.trim().isEmpty()) {
            return false;
        }
        return dni.matches("\\d{8}");
    }

    public boolean hasValidApellidoPaterno() {
        return apellidoPaterno != null &&
                !apellidoPaterno.trim().isEmpty() &&
                apellidoPaterno.length() >= 3;
    }

    public boolean hasValidAge() {
        return edad != null && edad > 0 && edad < 120;
    }

    public boolean hasValidEmail() {
        return email != null &&
                email.contains("@") &&
                email.contains(".") &&
                email.length() > 5;
    }

    public boolean hasValidName() {
        return name != null &&
                !name.trim().isEmpty() &&
                name.length() >= 2;
    }

    public boolean isMinor(int maxAge) {
        return this.edad != null && this.edad < maxAge;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", apellidoPaterno='" + apellidoPaterno + '\'' +
                ", apellidoMaterno='" + apellidoMaterno + '\'' +
                ", edad=" + edad +
                ", dni='" + dni + '\'' +
                ", numeroTelefonico='" + numeroTelefonico + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                '}';
    }

}
