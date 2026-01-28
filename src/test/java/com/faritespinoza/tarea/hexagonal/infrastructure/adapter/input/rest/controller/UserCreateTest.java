package com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.faritespinoza.tarea.hexagonal.application.port.input.UserUseCase;
import com.faritespinoza.tarea.hexagonal.domain.model.User;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.dto.UserRequest;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.dto.UserResponse;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.rest.mapper.UserRestMapper;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.input.security.SpringSecurity;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.security.AuthFilter;
import com.faritespinoza.tarea.hexagonal.infrastructure.adapter.output.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(SpringSecurity.class)
class UserCreateTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserUseCase userUseCase;

    @MockBean
    private UserRestMapper userRestMapper;

    @MockBean
    private AuthFilter authFilter;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crearUsuario_conCamposNuevos_OK() throws Exception {

        UserRequest request = new UserRequest(
                "Farit",
                "Espinoza",
                "Tuesta",
                "12345678",
                35,
                "987654321",
                "test@example.com",
                "password",
                null
        );

        User saved = User.builder()
                .name("Farit")
                .apellidoPaterno("Espinoza")
                .apellidoMaterno("Tuesta")
                .edad(35)
                .dni("12345678")
                .numeroTelefonico("987654321")
                .email("test@example.com")
                .build();

        UserResponse response = new UserResponse(
                1L,
                "Farit",
                "Espinoza",
                "Tuesta",
                "12345678",
                35,
                "987654321",
                "test@example.com",
                null
        );

        when(userRestMapper.toDomain(any(UserRequest.class))).thenReturn(saved);
        when(userUseCase.createUser(any(User.class))).thenReturn(saved);
        when(userRestMapper.toResponse(any(User.class))).thenReturn(response);

        mockMvc.perform(
                post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.apellidoMaterno").value("Tuesta"))
        .andExpect(jsonPath("$.edad").value(35))
        .andExpect(jsonPath("$.dni").value("12345678"))
        .andExpect(jsonPath("$.numeroTelefonico").value("987654321"));
    }
}