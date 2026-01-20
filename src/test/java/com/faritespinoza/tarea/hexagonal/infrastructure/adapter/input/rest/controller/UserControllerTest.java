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
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(SpringSecurity.class)
class UserControllerTest {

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

    private User user;
    private UserRequest userRequest;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() throws ServletException, IOException {
        user = User.builder().id(1L).name("Test").email("test@example.com").dni("12345678").build();
        userRequest = new UserRequest("Test", "User", "Test", "12345678", 25, "987654321", "test@example.com", "password", null);
        userResponse = new UserResponse(1L, "Test", "User", "Test", "12345678", 25, "987654321", "test@example.com", null);

        // CONFIGURACIÓN CRÍTICA:
        // Enseñamos al mock del filtro a "dejar pasar" la petición al siguiente eslabón (el controlador).
        doAnswer(invocation -> {
            HttpServletRequest request = invocation.getArgument(0);
            HttpServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(authFilter).doFilter(any(), any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateUser_Success() throws Exception {
        // Given
        when(userRestMapper.toDomain(any(UserRequest.class))).thenReturn(user);
        when(userUseCase.createUser(any(User.class))).thenReturn(user);
        when(userRestMapper.toResponse(any(User.class))).thenReturn(userResponse);

        // When & Then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(userResponse.getId()))
                .andExpect(jsonPath("$.name").value(userResponse.getName()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateUser_BadRequest() throws Exception {
        // Given
        when(userRestMapper.toDomain(any(UserRequest.class))).thenReturn(user);
        when(userUseCase.createUser(any(User.class))).thenThrow(new IllegalArgumentException("Invalid data"));

        // When & Then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testFindByDni_Success() throws Exception {
        // Given
        when(userUseCase.findByDni("12345678")).thenReturn(Optional.of(user));
        when(userRestMapper.toResponse(any(User.class))).thenReturn(userResponse);

        // When & Then
        mockMvc.perform(get("/api/users/search/dni/{dni}", "12345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dni").value("12345678"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testFindByDni_NotFound() throws Exception {
        // Given
        when(userUseCase.findByDni("12345678")).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/users/search/dni/{dni}", "12345678"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void testGetUser_Success() throws Exception {
        // Given
        when(userUseCase.findUserById(1L)).thenReturn(Optional.of(user));
        when(userRestMapper.toResponse(any(User.class))).thenReturn(userResponse);

        // When & Then
        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser
    void testGetUser_NotFound() throws Exception {
        // Given
        when(userUseCase.findUserById(1L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isNotFound());
    }
}
