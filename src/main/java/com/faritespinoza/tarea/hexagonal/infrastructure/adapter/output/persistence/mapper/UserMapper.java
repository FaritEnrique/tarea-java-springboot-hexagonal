package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.mapper;

import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.domain.model.Role;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.dto.UserRequest; // Importar DTOs
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.dto.UserResponse; // Importar DTOs
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.persistence.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", imports = {Role.class})
public interface UserMapper {

    @Mapping(target = "roleName", source = "role")
    UserEntity toEntity(User domain);

    @Mapping(target = "role", expression = "java(Role.valueOf(entity.getRoleName()))")
    User toDomain(UserEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "enabled", constant = "true")

    User toDomain(UserRequest request); // MapStruct mapeará los campos que coincidan (name, email, dni, password, etc.)

    UserResponse toResponse(User domain);
}