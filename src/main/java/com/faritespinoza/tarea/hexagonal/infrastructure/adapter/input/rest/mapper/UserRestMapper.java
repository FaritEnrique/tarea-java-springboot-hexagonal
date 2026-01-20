package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.mapper;

import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.dto.UserRequest;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserRestMapper {

    User toDomain(UserRequest userRequest);

    UserResponse toResponse(User user);

    List<UserResponse> toResponse(List<User> userList);
}