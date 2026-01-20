package com.faritespinoza.tarea.hexagonal.domain.model;

import lombok.Getter;

@Getter
public enum Role {
    ADMIN("ADMIN"),
    MONITOR("MONITOR"),
    USER("USER");

    private final String name;

    Role(String name) {
        this.name = name;
    }
}